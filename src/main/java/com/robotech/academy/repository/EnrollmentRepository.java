package com.robotech.academy.repository;

import com.robotech.academy.domain.Enrollment;
import com.robotech.academy.domain.EnrollmentStatus;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.Optional;

/** CRUD and lookup queries for {@link Enrollment}, backed by Hibernate ORM. */
@ApplicationScoped
public class EnrollmentRepository {

    @Inject
    EntityManager em;

    public Enrollment save(Enrollment enrollment) {
        em.persist(enrollment);
        return enrollment;
    }

    public List<Enrollment> findByStudentIdOrderByEnrolledOnDesc(Long studentId) {
        return em.createQuery(
                "select e from Enrollment e where e.student.id = :studentId order by e.enrolledOn desc", Enrollment.class)
                .setParameter("studentId", studentId)
                .getResultList();
    }

    public Optional<Enrollment> findByStudentIdAndCourseId(Long studentId, String courseId) {
        return em.createQuery(
                "select e from Enrollment e where e.student.id = :studentId and e.courseId = :courseId",
                Enrollment.class)
                .setParameter("studentId", studentId)
                .setParameter("courseId", courseId)
                .getResultList()
                .stream()
                .findFirst();
    }

    public List<Enrollment> findByStudentIdAndStatus(Long studentId, EnrollmentStatus status) {
        return em.createQuery(
                "select e from Enrollment e where e.student.id = :studentId and e.status = :status", Enrollment.class)
                .setParameter("studentId", studentId)
                .setParameter("status", status)
                .getResultList();
    }

    public List<Enrollment> findByStudentIdAndPassedTrue(Long studentId) {
        return em.createQuery(
                "select e from Enrollment e where e.student.id = :studentId and e.passed = true", Enrollment.class)
                .setParameter("studentId", studentId)
                .getResultList();
    }

    @Transactional
    public void deleteAll() {
        em.createQuery("delete from Enrollment").executeUpdate();
    }
}
