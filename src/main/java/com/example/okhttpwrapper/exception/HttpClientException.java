package com.example.okhttpwrapper.exception;

/**
 * Base exception for HTTP client errors.
 */
public class HttpClientException extends RuntimeException {
    private final int statusCode;
    private final String responseBody;

    public HttpClientException(String message) {
        super(message);
        this.statusCode = -1;
        this.responseBody = null;
    }

    public HttpClientException(String message, Throwable cause) {
        super(message, cause);
        this.statusCode = -1;
        this.responseBody = null;
    }

    public HttpClientException(String message, int statusCode, String responseBody) {
        super(message);
        this.statusCode = statusCode;
        this.responseBody = responseBody;
    }

    public HttpClientException(String message, int statusCode, String responseBody, Throwable cause) {
        super(message, cause);
        this.statusCode = statusCode;
        this.responseBody = responseBody;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public String getResponseBody() {
        return responseBody;
    }

    public boolean hasStatusCode() {
        return statusCode > 0;
    }
}
