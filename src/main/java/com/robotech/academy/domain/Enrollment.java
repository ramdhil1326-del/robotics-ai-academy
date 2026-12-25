package com.robotech.academy.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * A student's enrollment in a course. Business rules around payment status,
 * exam results and certificates live in {@link com.robotech.academy.service.EnrollmentService}
 * and are written back here through the entity.
 */
@Entity
@Table(
        name = "enrollments",
        uniqueConstraints = @UniqueConstraint(name = "uk_enrollment_student_course", columnNames = {"student_id", "course_id"})
)
public class Enrollment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @Column(name = "course_id", nullable = false, length = 60)
    private String courseId;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal fee;

    @Column(nullable = false, length = 60)
    private String payment;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private EnrollmentStatus status;

    @Column
    private Integer score;

    @Column(nullable = false)
    private boolean passed = false;

    @Column(name = "cert_id", length = 80)
    private String certId;

    @Column(name = "cert_date")
    private LocalDate certDate;

    @Column(name = "enrolled_on", nullable = false)
    private LocalDate enrolledOn;

    protected Enrollment() {
    }

    public Enrollment(Student student, String courseId, BigDecimal fee, String payment, LocalDate enrolledOn) {
        this.student = student;
        this.courseId = courseId;
        this.fee = fee;
        this.payment = payment;
        this.status = payment.toLowerCase().startsWith("pay later")
                ? EnrollmentStatus.PENDING_PAYMENT
                : EnrollmentStatus.ACTIVE;
        this.enrolledOn = enrolledOn;
    }

    public Long getId() { return id; }
    public Student getStudent() { return student; }
    public String getCourseId() { return courseId; }
    public BigDecimal getFee() { return fee; }
    public String getPayment() { return payment; }
    public EnrollmentStatus getStatus() { return status; }
    public void setStatus(EnrollmentStatus status) { this.status = status; }
    public Integer getScore() { return score; }
    public void setScore(Integer score) { this.score = score; }
    public boolean isPassed() { return passed; }
    public void setPassed(boolean passed) { this.passed = passed; }
    public String getCertId() { return certId; }
    public void setCertId(String certId) { this.certId = certId; }
    public LocalDate getCertDate() { return certDate; }
    public void setCertDate(LocalDate certDate) { this.certDate = certDate; }
    public LocalDate getEnrolledOn() { return enrolledOn; }

    public boolean isPaid() {
        return status == EnrollmentStatus.ACTIVE || status == EnrollmentStatus.COMPLETED;
    }
}