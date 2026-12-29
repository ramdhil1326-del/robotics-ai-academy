package com.robotech.academy.service;

import com.robotech.academy.config.AcademyProperties;
import com.robotech.academy.config.ContentConfig;
import com.robotech.academy.domain.Course;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.util.List;

/**
 * Read-only access to the course catalogue. The pass mark is configured in
 * {@code application.properties} ({@code academy.pass-mark}) and read through
 * {@link AcademyProperties}; {@link ExamService} grades against it.
 */
@ApplicationScoped
public class CourseService {

    private final ContentConfig.Catalog catalog;
    private final AcademyProperties academy;

    @Inject
    public CourseService(ContentConfig catalog, AcademyProperties academy) {
        this.catalog = catalog.catalog();
        this.academy = academy;
    }

    public List<Course> all() {
        return catalog.courses();
    }

    public Course require(String courseId) {
        return catalog.courses().stream()
                .filter(c -> c.id().equals(courseId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown course: " + courseId));
    }

    public Course requireOrNull(String courseId) {
        return catalog.courses().stream()
                .filter(c -> c.id().equals(courseId))
                .findFirst()
                .orElse(null);
    }

    public int passMark() {
        return academy.passMark();
    }
}
