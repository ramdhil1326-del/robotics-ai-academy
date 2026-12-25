package com.robotech.academy.dto;

import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record ExamSubmission(@NotEmpty List<Integer> answers) {
}