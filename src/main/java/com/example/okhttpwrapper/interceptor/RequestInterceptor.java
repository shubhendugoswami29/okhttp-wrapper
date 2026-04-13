package com.example.okhttpwrapper.interceptor;

import com.example.okhttpwrapper.model.HttpRequest;

/**
 * Interceptor for modifying requests before they are sent.
 */
@FunctionalInterface
public interface RequestInterceptor {
    /**
     * Intercept and modify the request.
     *
     * @param request the original request
     * @return the modified request
     */
    HttpRequest intercept(HttpRequest request);
}
