package com.robotech.academy.web;

import com.robotech.academy.exception.BusinessRuleException;
import com.robotech.academy.exception.ResourceNotFoundException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Path;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Maps application exceptions to the stable JSON error shape used by the SPA:
 * {@code code}, {@code message}, {@code fieldErrors}.
 */
@Provider
public class GlobalExceptionMappers {

    @Provider
    public static class NotFoundExceptionMapper implements ExceptionMapper<ResourceNotFoundException> {
        @Override
        public Response toResponse(ResourceNotFoundException ex) {
            return error(Response.Status.NOT_FOUND, "NOT_FOUND", ex.getMessage(), Map.of());
        }
    }

    @Provider
    public static class BusinessRuleExceptionMapper implements ExceptionMapper<BusinessRuleException> {
        @Override
        public Response toResponse(BusinessRuleException ex) {
            return error(Response.Status.CONFLICT, "BUSINESS_RULE_VIOLATION", ex.getMessage(), Map.of());
        }
    }

    @Provider
    public static class IllegalArgumentExceptionMapper implements ExceptionMapper<IllegalArgumentException> {
        @Override
        public Response toResponse(IllegalArgumentException ex) {
            return error(Response.Status.BAD_REQUEST, "BAD_REQUEST", ex.getMessage(), Map.of());
        }
    }

    @Provider
    public static class ConstraintViolationExceptionMapper implements ExceptionMapper<jakarta.validation.ConstraintViolationException> {
        @Override
        public Response toResponse(jakarta.validation.ConstraintViolationException ex) {
            Map<String, String> fields = new LinkedHashMap<>();
            ex.getConstraintViolations().forEach(violation -> {
                String field = lastNodeName(violation.getPropertyPath());
                fields.putIfAbsent(field, violation.getMessage());
            });
            return error(Response.Status.BAD_REQUEST, "VALIDATION_FAILED",
                    "Please check the form fields.", fields);
        }
    }

    private static Response error(Response.Status status, String code, String message, Map<String, String> fields) {
        return Response.status(status)
                .type(MediaType.APPLICATION_JSON)
                .entity(new ApiError(code, message, fields))
                .build();
    }

    /** Last node name of a validation path, e.g. "email" for "/user/email". */
    private static String lastNodeName(Path path) {
        String name = "";
        for (Path.Node node : path) {
            name = node.getName();
        }
        return name;
    }
}
