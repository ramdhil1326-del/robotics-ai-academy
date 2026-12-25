package com.robotech.academy.dto;

public record CertificateDto(
        String type,
        String academyName,
        String studentName,
        String courseTitle,
        int score,
        String certId,
        String certDate,
        String signatureLine
) {
}