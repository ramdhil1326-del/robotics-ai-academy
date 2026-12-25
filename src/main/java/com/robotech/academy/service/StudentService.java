package com.robotech.academy.service;

import com.robotech.academy.domain.Student;
import com.robotech.academy.dto.StudentDto;
import com.robotech.academy.exception.ResourceNotFoundException;
import com.robotech.academy.repository.StudentRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

/** Loads the student profile behind the authenticated session. */
@ApplicationScoped
public class StudentService {

    private final StudentRepository students;

    @Inject
    public StudentService(StudentRepository students) {
        this.students = students;
    }

    @Transactional
    public Student requireByEmail(String email) {
        return students.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));
    }

    @Transactional
    public StudentDto dtoForEmail(String email) {
        Student student = requireByEmail(email);
        return StudentDto.from(student);
    }
}
