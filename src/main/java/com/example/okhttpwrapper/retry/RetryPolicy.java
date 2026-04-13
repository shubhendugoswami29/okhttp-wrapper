package com.example.okhttpwrapper.retry;

import java.util.concurrent.TimeUnit;

/**
 * Configuration for retry behavior with exponential backoff.
 */
public class RetryPolicy {
    private final int maxRetries;
    private final long initialDelay;
    private final long maxDelay;
    private final double backoffMultiplier;
    private final TimeUnit timeUnit;

    private RetryPolicy(Builder builder) {
        this.maxRetries = builder.maxRetries;
        this.initialDelay = builder.initialDelay;
        this.maxDelay = builder.maxDelay;
        this.backoffMultiplier = builder.backoffMultiplier;
        this.timeUnit = builder.timeUnit;
    }

    public int getMaxRetries() {
        return maxRetries;
    }

    public long getInitialDelay() {
        return initialDelay;
    }

    public long getMaxDelay() {
        return maxDelay;
    }

    public double getBackoffMultiplier() {
        return backoffMultiplier;
    }

    public TimeUnit getTimeUnit() {
        return timeUnit;
    }

    /**
     * Calculate the delay for a specific retry attempt.
     *
     * @param attempt the attempt number (0-based)
     * @return the delay in milliseconds
     */
    public long calculateDelay(int attempt) {
        long delay = (long) (initialDelay * Math.pow(backoffMultiplier, attempt));
        return timeUnit.toMillis(Math.min(delay, maxDelay));
    }

    /**
     * Default retry policy with no retries.
     */
    public static RetryPolicy none() {
        return new Builder().build();
    }

    /**
     * Default retry policy with 3 retries and exponential backoff.
     */
    public static RetryPolicy defaultPolicy() {
        return new Builder()
                .maxRetries(3)
                .initialDelay(1, TimeUnit.SECONDS)
                .maxDelay(30, TimeUnit.SECONDS)
                .backoffMultiplier(2.0)
                .build();
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private int maxRetries = 0;
        private long initialDelay = 1000;
        private long maxDelay = 30000;
        private double backoffMultiplier = 2.0;
        private TimeUnit timeUnit = TimeUnit.MILLISECONDS;

        public Builder maxRetries(int maxRetries) {
            this.maxRetries = maxRetries;
            return this;
        }

        public Builder initialDelay(long delay, TimeUnit unit) {
            this.initialDelay = unit.toMillis(delay);
            return this;
        }

        public Builder maxDelay(long delay, TimeUnit unit) {
            this.maxDelay = unit.toMillis(delay);
            return this;
        }

        public Builder backoffMultiplier(double multiplier) {
            this.backoffMultiplier = multiplier;
            return this;
        }

        public Builder timeUnit(TimeUnit timeUnit) {
            this.timeUnit = timeUnit;
            return this;
        }

        public RetryPolicy build() {
            return new RetryPolicy(this);
        }
    }
}
