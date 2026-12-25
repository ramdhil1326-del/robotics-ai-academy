package com.robotech.academy.service;

import com.robotech.academy.domain.AuditLog;
import com.robotech.academy.domain.Student;
import com.robotech.academy.dto.RegisterRequest;
import com.robotech.academy.exception.BusinessRuleException;
import com.robotech.academy.repository.AuditLogRepository;
import com.robotech.academy.repository.StudentRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.mindrot.jbcrypt.BCrypt;

/**
 * Registration and authentication rules. Passwords are hashed with BCrypt before
 * storage (the {@code $2a$} format is compatible with the former Spring Security encoder).
 */
@ApplicationScoped
public class AuthService {

    private final StudentRepository students;
    private final AuditLogRepository audit;

    @Inject
    public AuthService(StudentRepository students, AuditLogRepository audit) {
        this.students = students;
        this.audit = audit;
    }

    @Transactional
    public Student register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();
        if (students.existsByEmail(email)) {
            throw new BusinessRuleException("This email is already registered. Please log in instead.");
        }
        Student student = new Student(
                request.name().trim(),
                email,
                BCrypt.hashpw(request.password(), BCrypt.gensalt()),
                request.phone() == null ? null : request.phone().trim());
        students.save(student);
        audit.save(new AuditLog(student.getId(), "REGISTER", email));
        return student;
    }

    /** Returns the student if credentials are valid, otherwise null. */
    @Transactional
    public Student authenticate(String email, String password) {
        return students.findByEmail(email.trim().toLowerCase())
                .filter(s -> BCrypt.checkpw(password, s.getPasswordHash()))
                .orElse(null);
    }

    public String newCertificateId(String courseId) {
        String suffix = courseId.toUpperCase().replaceAll("[^A-Z]", "").substring(0, Math.min(4, courseId.length()));
        long millis = System.currentTimeMillis();
        return "RTA-" + suffix + "-" + Long.toHexString(millis).toUpperCase();
    }
}
