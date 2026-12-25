package com.robotech.academy.dto;

/** Public view of a course; hides nothing sensitive, but keeps the API explicit. */
public record CourseDto(
        String id,
        String title,
        String level,
        int fee,
        String description,
        java.util.List<String> modules
) {
}