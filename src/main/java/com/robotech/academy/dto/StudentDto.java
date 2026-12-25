package com.robotech.academy.dto;

/** Public student profile (never includes the password hash). */
public record StudentDto(Long id, String name, String email, String phone) {
    public static StudentDto from(com.robotech.academy.domain.Student student) {
        return new StudentDto(student.getId(), student.getName(), student.getEmail(), student.getPhone());
    }
}