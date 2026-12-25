package com.robotech.academy.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;

/**
 * An awarded R&D internship. Eligibility (top exam score >= 80) is enforced
 * by {@link com.robotech.academy.service.InternshipService} before creation.
 */
@Entity
@Table(name = "internships")
public class Internship {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "cert_id", nullable = false, unique = true, length = 80)
    private String certId;

    @Column(name = "course_id", nullable = false, length = 60)
    private String courseId;

    @Column(nullable = false)
    private Integer score;

    @Column(name = "started_on", nullable = false)
    private LocalDate startedOn;

    @Column(name = "duration_weeks", nullable = false)
    private Integer durationWeeks;

    protected Internship() {
    }

    public Internship(Long studentId, String certId, String courseId, Integer score,
                      LocalDate startedOn, Integer durationWeeks) {
        this.studentId = studentId;
        this.certId = certId;
        this.courseId = courseId;
        this.score = score;
        this.startedOn = startedOn;
        this.durationWeeks = durationWeeks;
    }

    public Long getId() { return id; }
    public Long getStudentId() { return studentId; }
    public String getCertId() { return certId; }
    public String getCourseId() { return courseId; }
    public Integer getScore() { return score; }
    public LocalDate getStartedOn() { return startedOn; }
    public Integer getDurationWeeks() { return durationWeeks; }
}