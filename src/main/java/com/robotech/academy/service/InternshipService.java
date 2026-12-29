package com.robotech.academy.service;

import com.robotech.academy.config.AcademyProperties;
import com.robotech.academy.config.ContentConfig;
import com.robotech.academy.domain.Enrollment;
import com.robotech.academy.domain.Internship;
import com.robotech.academy.dto.CertificateDto;
import com.robotech.academy.exception.BusinessRuleException;
import com.robotech.academy.exception.ResourceNotFoundException;
import com.robotech.academy.repository.EnrollmentRepository;
import com.robotech.academy.repository.InternshipRepository;
import com.robotech.academy.repository.StudentRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * Internship eligibility: the student must have a passed exam at or above the
 * configured threshold. Certificates are derived from persisted data.
 */
@ApplicationScoped
public class InternshipService {

    private final InternshipRepository internships;
    private final EnrollmentRepository enrollments;
    private final StudentRepository students;
    private final CourseService courses;
    private final ContentConfig.Catalog catalog;
    private final AcademyProperties academy;

    @Inject
    public InternshipService(InternshipRepository internships,
                            EnrollmentRepository enrollments,
                            StudentRepository students,
                            CourseService courses,
                            ContentConfig catalog,
                            AcademyProperties academy) {
        this.internships = internships;
        this.enrollments = enrollments;
        this.students = students;
        this.courses = courses;
        this.catalog = catalog.catalog();
        this.academy = academy;
    }

    public record Eligibility(boolean eligible, String basisCourseId, Integer basisScore, String message) {
    }

    @Transactional
    public Eligibility check(Long studentId) {
        ContentConfig.Catalog c = catalog;
        int minScore = c.internshipPolicy().minScore();
        List<Enrollment> passed = enrollments.findByStudentIdAndPassedTrue(studentId).stream()
                .filter(e -> e.getScore() != null && e.getScore() >= minScore)
                .sorted((a, b) -> b.getScore() - a.getScore())
                .toList();
        if (passed.isEmpty()) {
            return new Eligibility(false, null, null,
                    "You are not eligible yet. Pass a course with " + minScore + "% or higher to unlock the internship.");
        }
        Enrollment best = passed.get(0);
        return new Eligibility(true, best.getCourseId(), best.getScore(),
                "You are eligible. Your top result is " + best.getScore() + "% in "
                        + courses.require(best.getCourseId()).title() + ".");
    }

    @Transactional
    public Internship claim(Long studentId) {
        if (internships.existsByStudentId(studentId)) {
            throw new BusinessRuleException("You have already accepted the internship.");
        }
        Eligibility eligibility = check(studentId);
        if (!eligibility.eligible()) {
            throw new BusinessRuleException(eligibility.message());
        }
        Internship internship = new Internship(
                studentId,
                "RTA-INT-" + Long.toHexString(System.currentTimeMillis()).toUpperCase(),
                eligibility.basisCourseId(),
                eligibility.basisScore(),
                LocalDate.now(),
                catalog.internshipPolicy().durationWeeks());
        internships.save(internship);
        return internship;
    }

    @Transactional
    public Internship get(Long studentId) {
        return internships.findByStudentId(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("No internship found for this student"));
    }

    public CertificateDto certificate(Internship internship) {
        var student = students.findById(internship.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));
        var course = courses.require(internship.getCourseId());
        return new CertificateDto(
                "Internship",
                academy.name(),
                student.getName(),
                course.title(),
                internship.getScore(),
                internship.getCertId(),
                internship.getStartedOn().toString(),
                "Head of R&D, " + academy.name()
        );
    }
}
