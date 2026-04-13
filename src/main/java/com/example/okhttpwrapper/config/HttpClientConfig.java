package com.example.okhttpwrapper.config;

import com.example.okhttpwrapper.interceptor.RequestInterceptor;
import com.example.okhttpwrapper.interceptor.ResponseInterceptor;
import com.example.okhttpwrapper.retry.RetryPolicy;
import com.example.okhttpwrapper.retry.RetryStrategy;
import com.example.okhttpwrapper.serializer.GsonSerializer;
import com.example.okhttpwrapper.serializer.JsonSerializer;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Configuration for the HTTP client.
 */
public class HttpClientConfig {
    private final long connectTimeout;
    private final long readTimeout;
    private final long writeTimeout;
    private final TimeUnit timeoutUnit;
    private final boolean followRedirects;
    private final boolean followSslRedirects;
    private final long cacheSize;
    private final File cacheDirectory;
    private final long cacheExpiration;
    private final RetryPolicy retryPolicy;
    private final RetryStrategy retryStrategy;
    private final JsonSerializer jsonSerializer;
    private final List<RequestInterceptor> requestInterceptors;
    private final List<ResponseInterceptor> responseInterceptors;
    private final boolean enableLogging;

    private HttpClientConfig(Builder builder) {
        this.connectTimeout = builder.connectTimeout;
        this.readTimeout = builder.readTimeout;
        this.writeTimeout = builder.writeTimeout;
        this.timeoutUnit = builder.timeoutUnit;
        this.followRedirects = builder.followRedirects;
        this.followSslRedirects = builder.followSslRedirects;
        this.cacheSize = builder.cacheSize;
        this.cacheDirectory = builder.cacheDirectory;
        this.cacheExpiration = builder.cacheExpiration;
        this.retryPolicy = builder.retryPolicy;
        this.retryStrategy = builder.retryStrategy;
        this.jsonSerializer = builder.jsonSerializer;
        this.requestInterceptors = new ArrayList<>(builder.requestInterceptors);
        this.responseInterceptors = new ArrayList<>(builder.responseInterceptors);
        this.enableLogging = builder.enableLogging;
    }

    public long getConnectTimeout() {
        return connectTimeout;
    }

    public long getReadTimeout() {
        return readTimeout;
    }

    public long getWriteTimeout() {
        return writeTimeout;
    }

    public TimeUnit getTimeoutUnit() {
        return timeoutUnit;
    }

    public boolean isFollowRedirects() {
        return followRedirects;
    }

    public boolean isFollowSslRedirects() {
        return followSslRedirects;
    }

    public long getCacheSize() {
        return cacheSize;
    }

    public File getCacheDirectory() {
        return cacheDirectory;
    }

    public long getCacheExpiration() {
        return cacheExpiration;
    }

    public RetryPolicy getRetryPolicy() {
        return retryPolicy;
    }

    public RetryStrategy getRetryStrategy() {
        return retryStrategy;
    }

    public JsonSerializer getJsonSerializer() {
        return jsonSerializer;
    }

    public List<RequestInterceptor> getRequestInterceptors() {
        return new ArrayList<>(requestInterceptors);
    }

    public List<ResponseInterceptor> getResponseInterceptors() {
        return new ArrayList<>(responseInterceptors);
    }

    public boolean isEnableLogging() {
        return enableLogging;
    }

    public boolean isCacheEnabled() {
        return cacheSize > 0 && cacheDirectory != null;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private long connectTimeout = 30;
        private long readTimeout = 30;
        private long writeTimeout = 30;
        private TimeUnit timeoutUnit = TimeUnit.SECONDS;
        private boolean followRedirects = true;
        private boolean followSslRedirects = true;
        private long cacheSize = 0;
        private File cacheDirectory;
        private long cacheExpiration = 7 * 24 * 60 * 60; // 7 days in seconds
        private RetryPolicy retryPolicy = RetryPolicy.none();
        private RetryStrategy retryStrategy = RetryStrategy.defaultStrategy();
        private JsonSerializer jsonSerializer = new GsonSerializer();
        private List<RequestInterceptor> requestInterceptors = new ArrayList<>();
        private List<ResponseInterceptor> responseInterceptors = new ArrayList<>();
        private boolean enableLogging = false;

        public Builder connectTimeout(long timeout, TimeUnit unit) {
            this.connectTimeout = timeout;
            this.timeoutUnit = unit;
            return this;
        }

        public Builder readTimeout(long timeout, TimeUnit unit) {
            this.readTimeout = timeout;
            this.timeoutUnit = unit;
            return this;
        }

        public Builder writeTimeout(long timeout, TimeUnit unit) {
            this.writeTimeout = timeout;
            this.timeoutUnit = unit;
            return this;
        }

        public Builder followRedirects(boolean follow) {
            this.followRedirects = follow;
            return this;
        }

        public Builder followSslRedirects(boolean follow) {
            this.followSslRedirects = follow;
            return this;
        }

        public Builder cacheSize(long size) {
            this.cacheSize = size;
            return this;
        }

        public Builder cacheDirectory(File directory) {
            this.cacheDirectory = directory;
            return this;
        }

        public Builder cacheExpiration(long expirationSeconds) {
            this.cacheExpiration = expirationSeconds;
            return this;
        }

        public Builder retryPolicy(RetryPolicy retryPolicy) {
            this.retryPolicy = retryPolicy;
            return this;
        }

        public Builder retryStrategy(RetryStrategy retryStrategy) {
            this.retryStrategy = retryStrategy;
            return this;
        }

        public Builder jsonSerializer(JsonSerializer serializer) {
            this.jsonSerializer = serializer;
            return this;
        }

        public Builder addRequestInterceptor(RequestInterceptor interceptor) {
            this.requestInterceptors.add(interceptor);
            return this;
        }

        public Builder addResponseInterceptor(ResponseInterceptor interceptor) {
            this.responseInterceptors.add(interceptor);
            return this;
        }

        public Builder enableLogging(boolean enable) {
            this.enableLogging = enable;
            return this;
        }

        public HttpClientConfig build() {
            return new HttpClientConfig(this);
        }
    }
}
