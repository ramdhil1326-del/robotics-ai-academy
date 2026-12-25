package com.robotech.academy.service;

import com.robotech.academy.domain.AuditLog;
import com.robotech.academy.domain.Course;
import com.robotech.academy.domain.Enrollment;
import com.robotech.academy.domain.EnrollmentStatus;
import com.robotech.academy.domain.Student;
import com.robotech.academy.dto.EnrollmentDto;
import com.robotech.academy.exception.BusinessRuleException;
import com.robotech.academy.exception.ResourceNotFoundException;
import com.robotech.academy.repository.AuditLogRepository;
import com.robotech.academy.repository.EnrollmentRepository;
import com.robotech.academy.repository.StudentRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Enrollment business rules: duplicate prevention, payment-method based status,
 * fee snapshot at enrollment time, and paid-status transitions.
 */
@ApplicationScoped
public class EnrollmentService {

    private final EnrollmentRepository enrollments;
    private final StudentRepository students;
    private final CourseService courses;
    private final AuditLogRepository audit;

    @Inject
    public EnrollmentService(EnrollmentRepository enrollments,
                            StudentRepository students,
                            CourseService courses,
                            AuditLogRepository audit) {
        this.enrollments = enrollments;
        this.students = students;
        this.courses = courses;
        this.audit = audit;
    }

    @Transactional
    public Enrollment enroll(Long studentId, String courseId, String payment) {
        Student student = students.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));
        Course course = courses.require(courseId);

        if (enrollments.findByStudentIdAndCourseId(studentId, courseId).isPresent()) {
            throw new BusinessRuleException("You are already enrolled in this course.");
        }

        Enrollment enrollment = new Enrollment(
                student,
                courseId,
                BigDecimal.valueOf(course.fee()),
                payment,
                LocalDate.now());
        enrollments.save(enrollment);
        audit.save(new AuditLog(
                studentId, "ENROLLMENT_CREATED", courseId + " / " + enrollment.getStatus()));
        return enrollment;
    }

    @Transactional
    public void markPaid(Long studentId, String courseId) {
        Enrollment enrollment = enrollments.findByStudentIdAndCourseId(studentId, courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Enrollment not found for this course"));
        if (enrollment.getStatus() == EnrollmentStatus.ACTIVE) {
            throw new BusinessRuleException("This enrollment is already active.");
        }
        enrollment.setStatus(EnrollmentStatus.ACTIVE);
        audit.save(new AuditLog(studentId, "PAYMENT_MARKED", courseId));
    }

    @Transactional
    public List<EnrollmentDto> listForStudent(Long studentId) {
        Map<String, String> titles = courses.all().stream()
                .collect(Collectors.toMap(Course::id, Course::title));
        return enrollments.findByStudentIdOrderByEnrolledOnDesc(studentId).stream()
                .map(e -> EnrollmentDto.from(e, titles.getOrDefault(e.getCourseId(), e.getCourseId())))
                .toList();
    }

    @Transactional
    public Enrollment requireEnrollment(Long studentId, String courseId) {
        return enrollments.findByStudentIdAndCourseId(studentId, courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Enrollment not found for this course"));
    }

    @Transactional
    public List<Enrollment> activeForStudent(Long studentId) {
        return enrollments.findByStudentIdAndStatus(studentId, EnrollmentStatus.ACTIVE);
    }
}
