package com.robotech.academy.dto;

import java.util.List;

/** Exam paper served to a student: questions and options only, no answers. */
public record ExamPaperDto(String courseId, String courseTitle, List<ExamQuestionDto> questions) {
}