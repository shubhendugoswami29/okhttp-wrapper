package com.example.okhttpwrapper.model;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Represents an HTTP response with status code, headers, and body.
 *
 * @param <T> the type of the response body
 */
public class HttpResponse<T> {
    private final int statusCode;
    private final String statusMessage;
    private final Map<String, String> headers;
    private final T body;
    private final boolean successful;
    private final boolean fromCache;

    private HttpResponse(Builder<T> builder) {
        this.statusCode = builder.statusCode;
        this.statusMessage = builder.statusMessage;
        this.headers = new HashMap<>(builder.headers);
        this.body = builder.body;
        this.successful = builder.successful;
        this.fromCache = builder.fromCache;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public String getStatusMessage() {
        return statusMessage;
    }

    public Map<String, String> getHeaders() {
        return new HashMap<>(headers);
    }

    public String getHeader(String name) {
        return headers.get(name);
    }

    public T getBody() {
        return body;
    }

    public boolean isSuccessful() {
        return successful;
    }

    public boolean isFromCache() {
        return fromCache;
    }

    public static <T> Builder<T> builder() {
        return new Builder<>();
    }

    public static class Builder<T> {
        private int statusCode;
        private String statusMessage;
        private Map<String, String> headers = new HashMap<>();
        private T body;
        private boolean successful;
        private boolean fromCache;

        public Builder<T> statusCode(int statusCode) {
            this.statusCode = statusCode;
            this.successful = statusCode >= 200 && statusCode < 300;
            return this;
        }

        public Builder<T> statusMessage(String statusMessage) {
            this.statusMessage = statusMessage;
            return this;
        }

        public Builder<T> header(String name, String value) {
            this.headers.put(name, value);
            return this;
        }

        public Builder<T> headers(Map<String, String> headers) {
            this.headers.putAll(headers);
            return this;
        }

        public Builder<T> body(T body) {
            this.body = body;
            return this;
        }

        public Builder<T> fromCache(boolean fromCache) {
            this.fromCache = fromCache;
            return this;
        }

        public HttpResponse<T> build() {
            return new HttpResponse<>(this);
        }
    }
}
