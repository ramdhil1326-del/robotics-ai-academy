package com.robotech.academy.dto;

public record ExamResultDto(
        String courseId,
        String courseTitle,
        int score,
        int passMark,
        boolean passed,
        String certId,
        String certDate,
        String message
) {
}