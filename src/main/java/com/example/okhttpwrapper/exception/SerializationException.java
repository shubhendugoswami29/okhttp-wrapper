package com.example.okhttpwrapper.exception;

/**
 * Exception thrown when JSON serialization or deserialization fails.
 */
public class SerializationException extends HttpClientException {

    public SerializationException(String message) {
        super(message);
    }

    public SerializationException(String message, Throwable cause) {
        super(message, cause);
    }
}
