package com.example.okhttpwrapper.interceptor;

import com.example.okhttpwrapper.model.HttpResponse;

/**
 * Interceptor for modifying or processing responses.
 */
@FunctionalInterface
public interface ResponseInterceptor {
    /**
     * Intercept and modify the response.
     *
     * @param response the original response
     * @return the modified response
     */
    HttpResponse intercept(HttpResponse response);
}
