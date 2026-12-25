package com.robotech.academy.service;

import com.robotech.academy.config.AcademyProperties;
import com.robotech.academy.config.ContentConfig;
import com.robotech.academy.domain.Course;
import com.robotech.academy.domain.Enrollment;
import com.robotech.academy.domain.Student;
import com.robotech.academy.dto.ExamPaperDto;
import com.robotech.academy.dto.ExamQuestionDto;
import com.robotech.academy.dto.ExamResultDto;
import com.robotech.academy.exception.ResourceNotFoundException;
import com.robotech.academy.repository.EnrollmentRepository;
import com.robotech.academy.repository.StudentRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.List;

/**
 * Exam grading. The correct answers never leave the server: the client submits
 * answer indexes, and only the resulting score and pass/fail are returned.
 */
@ApplicationScoped
public class ExamService {

    private final EnrollmentRepository enrollments;
    private final StudentRepository students;
    private final CourseService courses;
    private final AuthService auth;
    private final AcademyProperties properties;

    @Inject
    public ExamService(EnrollmentRepository enrollments,
                      StudentRepository students,
                      CourseService courses,
                      AuthService auth,
                      AcademyProperties properties) {
        this.enrollments = enrollments;
        this.students = students;
        this.courses = courses;
        this.auth = auth;
        this.properties = properties;
    }

    @Transactional
    public List<ExamPaperDto> papersForStudent(Long studentId) {
        return enrollments.findByStudentIdAndPassedTrue(studentId).stream()
                .map(en -> toPaper(en.getCourseId()))
                .toList();
    }

    @Transactional
    public List<ExamPaperDto> papersForEnrollment(Long studentId, String courseId) {
        return List.of(toPaper(courseId));
    }

    private ExamPaperDto toPaper(String courseId) {
        Course course = courses.require(courseId);
        List<ExamQuestionDto> questions = course.exam().stream()
                .map(q -> new ExamQuestionDto(q.question(), q.options()))
                .toList();
        return new ExamPaperDto(course.id(), course.title(), questions);
    }

    @Transactional
    public ExamResultDto submit(Long studentId, String courseId, List<Integer> answers) {
        Enrollment enrollment = enrollments.findByStudentIdAndCourseId(studentId, courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Enrollment not found for this course"));

        if (enrollment.isPassed()) {
            throw new IllegalStateException("Already passed this course");
        }
        Course course = courses.require(courseId);
        if (answers.size() != course.exam().size()) {
            throw new IllegalArgumentException("Expected " + course.exam().size() + " answers");
        }

        int correct = 0;
        for (int i = 0; i < answers.size(); i++) {
            Integer answer = answers.get(i);
            if (answer != null && answer >= 0 && answer < course.exam().get(i).options().size()
                    && answer == course.exam().get(i).answerIndex()) {
                correct++;
            }
        }
        int score = Math.round(correct * 100f / course.exam().size());
        boolean passed = score >= properties.passMark();

        enrollment.setScore(score);
        enrollment.setPassed(passed);
        if (passed) {
            enrollment.setCertId(auth.newCertificateId(courseId));
            enrollment.setCertDate(java.time.LocalDate.now());
        }
        return new ExamResultDto(
                courseId,
                course.title(),
                score,
                properties.passMark(),
                passed,
                enrollment.getCertId(),
                enrollment.getCertDate() == null ? null : enrollment.getCertDate().toString(),
                passed
                        ? "You passed with " + score + "%. Your certificate is ready."
                        : "You scored " + score + "%. You need " + properties.passMark() + "% to pass."
        );
    }
}
