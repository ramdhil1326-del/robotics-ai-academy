package com.robotech.academy.domain;

import java.util.List;

/**
 * Static course catalogue. Business logic (fees, exam grading, pass mark) is handled
 * by {@code CourseService} and {@code EnrollmentService}; this object is just data.
 */
public record Course(
        String id,
        String title,
        String level,
        String levelKey,       // BASIC | INTERMEDIATE | ADVANCED, drives the UI badge colour
        int fee,
        String description,
        List<String> modules,
        List<ExamQuestion> exam
) {
    public record ExamQuestion(String question, List<String> options, int answerIndex) {
    }
}