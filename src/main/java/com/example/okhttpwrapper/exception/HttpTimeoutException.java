package com.example.okhttpwrapper.exception;

/**
 * Exception thrown when an HTTP request times out.
 */
public class HttpTimeoutException extends HttpClientException {

    public HttpTimeoutException(String message) {
        super(message);
    }

    public HttpTimeoutException(String message, Throwable cause) {
        super(message, cause);
    }
}
