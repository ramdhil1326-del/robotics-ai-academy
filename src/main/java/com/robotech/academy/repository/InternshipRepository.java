package com.robotech.academy.repository;

import com.robotech.academy.domain.Internship;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

import java.util.Optional;

/** CRUD and lookup queries for {@link Internship}, backed by Hibernate ORM. */
@ApplicationScoped
public class InternshipRepository {

    @Inject
    EntityManager em;

    public Internship save(Internship internship) {
        em.persist(internship);
        return internship;
    }

    public Optional<Internship> findByStudentId(Long studentId) {
        return em.createQuery("select i from Internship i where i.studentId = :studentId", Internship.class)
                .setParameter("studentId", studentId)
                .getResultList()
                .stream()
                .findFirst();
    }

    public boolean existsByStudentId(Long studentId) {
        return em.createQuery("select count(i) from Internship i where i.studentId = :studentId", Long.class)
                .setParameter("studentId", studentId)
                .getSingleResult() > 0;
    }

    @Transactional
    public void deleteAll() {
        em.createQuery("delete from Internship").executeUpdate();
    }
}
