package com.robotech.academy.dto;

public record InternshipEligibilityDto(boolean eligible, String basisCourseId, Integer basisScore, String message) {
}