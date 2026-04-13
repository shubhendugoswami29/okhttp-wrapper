package com.example.okhttpwrapper.retry;

import java.io.IOException;
import java.net.SocketTimeoutException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Strategy for determining when to retry a failed request.
 */
public class RetryStrategy {
    private final Set<Integer> retryableStatusCodes;
    private final Set<Class<? extends Throwable>> retryableExceptions;
    private final boolean retryOnConnectionFailure;

    private RetryStrategy(Builder builder) {
        this.retryableStatusCodes = new HashSet<>(builder.retryableStatusCodes);
        this.retryableExceptions = new HashSet<>(builder.retryableExceptions);
        this.retryOnConnectionFailure = builder.retryOnConnectionFailure;
    }

    public boolean shouldRetry(int statusCode) {
        return retryableStatusCodes.contains(statusCode);
    }

    public boolean shouldRetry(Throwable throwable) {
        if (retryOnConnectionFailure && (throwable instanceof IOException)) {
            return true;
        }

        for (Class<? extends Throwable> exceptionClass : retryableExceptions) {
            if (exceptionClass.isInstance(throwable)) {
                return true;
            }
        }

        return false;
    }

    public static Builder builder() {
        return new Builder();
    }

    /**
     * Default strategy that retries on 5xx errors, timeouts, and connection failures.
     */
    public static RetryStrategy defaultStrategy() {
        return new Builder()
                .retryOnStatusCodes(500, 502, 503, 504)
                .retryOnException(SocketTimeoutException.class)
                .retryOnConnectionFailure(true)
                .build();
    }

    public static class Builder {
        private Set<Integer> retryableStatusCodes = new HashSet<>();
        private Set<Class<? extends Throwable>> retryableExceptions = new HashSet<>();
        private boolean retryOnConnectionFailure = false;

        public Builder retryOnStatusCodes(Integer... statusCodes) {
            this.retryableStatusCodes.addAll(Arrays.asList(statusCodes));
            return this;
        }

        @SafeVarargs
        public final Builder retryOnException(Class<? extends Throwable>... exceptionClasses) {
            this.retryableExceptions.addAll(Arrays.asList(exceptionClasses));
            return this;
        }

        public Builder retryOnConnectionFailure(boolean retry) {
            this.retryOnConnectionFailure = retry;
            return this;
        }

        public RetryStrategy build() {
            return new RetryStrategy(this);
        }
    }
}
