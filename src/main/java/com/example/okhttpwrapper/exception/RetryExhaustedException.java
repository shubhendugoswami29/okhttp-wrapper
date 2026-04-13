package com.example.okhttpwrapper.exception;

/**
 * Exception thrown when all retry attempts have been exhausted.
 */
public class RetryExhaustedException extends HttpClientException {
    private final int attempts;

    public RetryExhaustedException(String message, int attempts) {
        super(message + " (attempts: " + attempts + ")");
        this.attempts = attempts;
    }

    public RetryExhaustedException(String message, int attempts, Throwable cause) {
        super(message + " (attempts: " + attempts + ")", cause);
        this.attempts = attempts;
    }

    public int getAttempts() {
        return attempts;
    }
}
