package com.robotech.academy.dto;

import java.util.List;

/** Exam questions exposed to the client; the correct answers are never included. */
public record ExamQuestionDto(String question, List<String> options) {
}