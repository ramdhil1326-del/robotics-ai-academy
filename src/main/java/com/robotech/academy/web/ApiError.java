package com.robotech.academy.web;

import java.util.Map;

/**
 * Standard JSON error body returned by all API failures. Mirrors the shape of the
 * former Spring {@code ApiError} record: {@code code}, {@code message}, {@code fieldErrors}.
 */
public record ApiError(String code, String message, Map<String, String> fieldErrors) {

    public static ApiError of(String code, String message) {
        return new ApiError(code, message, Map.of());
    }

    public static ApiError withFields(String code, String message, Map<String, String> fieldErrors) {
        return new ApiError(code, message, fieldErrors);
    }
}
