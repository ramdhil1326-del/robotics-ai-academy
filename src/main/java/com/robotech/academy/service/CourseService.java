package com.robotech.academy.service;

import com.robotech.academy.config.ContentConfig;
import com.robotech.academy.domain.Course;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.util.List;

/**
 * Read-only access to the course catalogue. The pass mark lives in
 * {@code ContentConfig.PASS_MARK} and is used by {@link ExamService} via
 * {@code AcademyProperties.passMark} for grading.
 */
@ApplicationScoped
public class CourseService {

    private final ContentConfig.Catalog catalog;

    @Inject
    public CourseService(ContentConfig catalog) {
        this.catalog = catalog.catalog();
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
        return ContentConfig.PASS_MARK;
    }
}
