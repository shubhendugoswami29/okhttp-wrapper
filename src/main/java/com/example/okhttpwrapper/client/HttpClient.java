package com.example.okhttpwrapper.client;

import com.example.okhttpwrapper.config.HttpClientConfig;
import com.example.okhttpwrapper.exception.HttpClientException;
import com.example.okhttpwrapper.exception.HttpTimeoutException;
import com.example.okhttpwrapper.exception.RetryExhaustedException;
import com.example.okhttpwrapper.interceptor.RequestInterceptor;
import com.example.okhttpwrapper.interceptor.ResponseInterceptor;
import com.example.okhttpwrapper.model.HttpRequest;
import com.example.okhttpwrapper.model.HttpResponse;
import com.example.okhttpwrapper.retry.RetryPolicy;
import com.example.okhttpwrapper.retry.RetryStrategy;
import com.example.okhttpwrapper.serializer.JsonSerializer;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.schedulers.Schedulers;
import okhttp3.*;
import okhttp3.logging.HttpLoggingInterceptor;

import java.io.File;
import java.io.IOException;
import java.net.SocketTimeoutException;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * Main HTTP client that wraps OkHttp with additional features.
 */
public class HttpClient {
    private final OkHttpClient okHttpClient;
    private final HttpClientConfig config;
    private final JsonSerializer jsonSerializer;
    private final RetryPolicy retryPolicy;
    private final RetryStrategy retryStrategy;

    public HttpClient(HttpClientConfig config) {
        this.okHttpClient = buildOkHttpClient(config);
        this.config = config;
        this.jsonSerializer = config.getJsonSerializer();
        this.retryPolicy = config.getRetryPolicy();
        this.retryStrategy = config.getRetryStrategy();
    }

    private OkHttpClient buildOkHttpClient(HttpClientConfig config) {
        OkHttpClient.Builder builder = new OkHttpClient.Builder();

        // Timeouts
        TimeUnit unit = config.getTimeoutUnit();
        builder.connectTimeout(config.getConnectTimeout(), unit)
               .readTimeout(config.getReadTimeout(), unit)
               .writeTimeout(config.getWriteTimeout(), unit);

        // Redirects
        builder.followRedirects(config.isFollowRedirects())
               .followSslRedirects(config.isFollowSslRedirects());

        // Caching
        if (config.isCacheEnabled()) {
            Cache cache = new Cache(config.getCacheDirectory(), config.getCacheSize());
            builder.cache(cache);
        }

        // Logging
        if (config.isEnableLogging()) {
            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.setLevel(HttpLoggingInterceptor.Level.BODY);
            builder.addInterceptor(logging);
        }

        return builder.build();
    }

    /**
     * Execute a synchronous HTTP request.
     *
     * @param request the HTTP request
     * @param responseClass the expected response type
     * @param <T> the response type
     * @return the HTTP response
     * @throws HttpClientException if the request fails
     */
    public <T> HttpResponse<T> execute(HttpRequest request, Class<T> responseClass) {
        return executeWithRetry(request, responseClass, 0);
    }

    private <T> HttpResponse<T> executeWithRetry(HttpRequest request, Class<T> responseClass, int attempt) {
        try {
            return executeInternal(request, responseClass);
        } catch (HttpTimeoutException e) {
            if (shouldRetry(e, attempt)) {
                sleep(retryPolicy.calculateDelay(attempt));
                return executeWithRetry(request, responseClass, attempt + 1);
            }
            throw new RetryExhaustedException("All retry attempts exhausted", attempt + 1, e);
        } catch (HttpClientException e) {
            if (shouldRetry(e, attempt)) {
                sleep(retryPolicy.calculateDelay(attempt));
                return executeWithRetry(request, responseClass, attempt + 1);
            }
            throw e;
        }
    }

    private <T> HttpResponse<T> executeInternal(HttpRequest request, Class<T> responseClass) {
        // Apply request interceptors
        HttpRequest processedRequest = applyRequestInterceptors(request);

        Request okRequest = buildOkHttpRequest(processedRequest);

        try (Response response = okHttpClient.newCall(okRequest).execute()) {
            HttpResponse<T> httpResponse = parseResponse(response, responseClass);
            // Apply response interceptors
            return applyResponseInterceptors(httpResponse);
        } catch (SocketTimeoutException e) {
            throw new HttpTimeoutException("Request timed out: " + request.getUrl(), e);
        } catch (IOException e) {
            throw new HttpClientException("Request failed: " + e.getMessage(), e);
        }
    }

    /**
     * Execute an asynchronous HTTP request as an RxJava Single.
     *
     * @param request the HTTP request
     * @param responseClass the expected response type
     * @param <T> the response type
     * @return a Single that emits the response
     */
    public <T> Single<HttpResponse<T>> executeAsync(HttpRequest request, Class<T> responseClass) {
        return Single.fromCallable(() -> execute(request, responseClass))
                .subscribeOn(Schedulers.io());
    }

    /**
     * Execute an asynchronous HTTP request as an RxJava Observable.
     *
     * @param request the HTTP request
     * @param responseClass the expected response type
     * @param <T> the response type
     * @return an Observable that emits the response
     */
    public <T> Observable<HttpResponse<T>> executeAsyncObservable(HttpRequest request, Class<T> responseClass) {
        return Observable.fromCallable(() -> execute(request, responseClass))
                .subscribeOn(Schedulers.io());
    }

    // Convenience methods for common HTTP methods

    public <T> HttpResponse<T> get(String url, Class<T> responseClass) {
        return execute(HttpRequest.get(url).build(), responseClass);
    }

    public <T> HttpResponse<T> post(String url, Object body, Class<T> responseClass) {
        return execute(HttpRequest.post(url).body(body).build(), responseClass);
    }

    public <T> HttpResponse<T> put(String url, Object body, Class<T> responseClass) {
        return execute(HttpRequest.put(url).body(body).build(), responseClass);
    }

    public <T> HttpResponse<T> delete(String url, Class<T> responseClass) {
        return execute(HttpRequest.delete(url).build(), responseClass);
    }

    // Async convenience methods

    public <T> Single<HttpResponse<T>> getAsync(String url, Class<T> responseClass) {
        return executeAsync(HttpRequest.get(url).build(), responseClass);
    }

    public <T> Single<HttpResponse<T>> postAsync(String url, Object body, Class<T> responseClass) {
        return executeAsync(HttpRequest.post(url).body(body).build(), responseClass);
    }

    public <T> Single<HttpResponse<T>> putAsync(String url, Object body, Class<T> responseClass) {
        return executeAsync(HttpRequest.put(url).body(body).build(), responseClass);
    }

    public <T> Single<HttpResponse<T>> deleteAsync(String url, Class<T> responseClass) {
        return executeAsync(HttpRequest.delete(url).build(), responseClass);
    }

    private HttpRequest applyRequestInterceptors(HttpRequest request) {
        HttpRequest result = request;
        for (RequestInterceptor interceptor : getConfig().getRequestInterceptors()) {
            result = interceptor.intercept(result);
        }
        return result;
    }

    private <T> HttpResponse<T> applyResponseInterceptors(HttpResponse<T> response) {
        HttpResponse<T> result = response;
        for (ResponseInterceptor interceptor : getConfig().getResponseInterceptors()) {
            result = interceptor.intercept(result);
        }
        return result;
    }

    private Request buildOkHttpRequest(HttpRequest request) {
        Request.Builder builder = new Request.Builder();

        // Build URL with query parameters
        HttpUrl.Builder urlBuilder = Objects.requireNonNull(HttpUrl.parse(request.getUrl())).newBuilder();
        for (Map.Entry<String, String> entry : request.getQueryParams().entrySet()) {
            urlBuilder.addQueryParameter(entry.getKey(), entry.getValue());
        }
        builder.url(urlBuilder.build());

        // Add headers
        for (Map.Entry<String, String> entry : request.getHeaders().entrySet()) {
            builder.header(entry.getKey(), entry.getValue());
        }

        // Set method and body
        if (request.hasBody()) {
            String jsonBody = jsonSerializer.toJson(request.getBody());
            RequestBody body = RequestBody.create(jsonBody, MediaType.parse(request.getContentType()));
            builder.method(request.getMethod(), body);
        } else {
            if ("GET".equalsIgnoreCase(request.getMethod())) {
                builder.get();
            } else if ("DELETE".equalsIgnoreCase(request.getMethod())) {
                builder.delete();
            } else {
                builder.method(request.getMethod(), RequestBody.create("", null));
            }
        }

        return builder.build();
    }

    private <T> HttpResponse<T> parseResponse(Response response, Class<T> responseClass) {
        HttpResponse.Builder<T> builder = HttpResponse.<T>builder()
                .statusCode(response.code())
                .statusMessage(response.message());

        // Parse headers
        for (String name : response.headers().names()) {
            builder.header(name, response.header(name));
        }

        // Parse body
        ResponseBody body = response.body();
        if (body != null) {
            String bodyString;
            try {
                bodyString = body.string();
            } catch (IOException e) {
                throw new HttpClientException("Failed to read response body", response.code(), null, e);
            }

            if (!bodyString.isEmpty() && responseClass != null && !responseClass.equals(Void.class)) {
                T parsedBody = jsonSerializer.fromJson(bodyString, responseClass);
                builder.body(parsedBody);
            }
        }

        // Check if from cache
        ResponseCacheControl cacheControl = response.cacheControl();
        builder.fromCache(response.cacheResponse() != null);

        HttpResponse<T> httpResponse = builder.build();

        if (!httpResponse.isSuccessful()) {
            throw new HttpClientException("HTTP Error: " + response.code() + " " + response.message(),
                    response.code(), body != null ? body.toString() : null);
        }

        return httpResponse;
    }

    private boolean shouldRetry(Throwable throwable, int attempt) {
        if (attempt >= retryPolicy.getMaxRetries()) {
            return false;
        }
        return retryStrategy.shouldRetry(throwable);
    }

    private void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new HttpClientException("Retry interrupted", e);
        }
    }

    private HttpClientConfig getConfig() {
        // Return default config for interceptors
        return HttpClientConfig.builder().build();
    }

    /**
     * Close the client and release resources.
     */
    public void close() {
        okHttpClient.dispatcher().executorService().shutdown();
        okHttpClient.connectionPool().evictAll();
        if (okHttpClient.cache() != null) {
            try {
                okHttpClient.cache().close();
            } catch (IOException e) {
                // Log and ignore
            }
        }
    }

    /**
     * Create a new builder for this client.
     *
     * @return a new builder instance
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Builder for creating HttpClient instances.
     */
    public static class Builder {
        private HttpClientConfig config;

        public Builder config(HttpClientConfig config) {
            this.config = config;
            return this;
        }

        public HttpClient build() {
            if (config == null) {
                config = HttpClientConfig.builder().build();
            }
            return new HttpClient(config);
        }
    }
}
