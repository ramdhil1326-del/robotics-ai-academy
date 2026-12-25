package com.robotech.academy.dto;

import com.robotech.academy.domain.Enrollment;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Enrollments as returned to the student (never includes the password hash or other users' data). */
public record EnrollmentDto(
        String courseId,
        String courseTitle,
        BigDecimal fee,
        String payment,
        String status,
        boolean passed,
        Integer score,
        String certId,
        LocalDate certDate
) {
    public static EnrollmentDto from(Enrollment e, String courseTitle) {
        return new EnrollmentDto(
                e.getCourseId(),
                courseTitle,
                e.getFee(),
                e.getPayment(),
                e.getStatus().name(),
                e.isPassed(),
                e.getScore(),
                e.getCertId(),
                e.getCertDate()
        );
    }
}