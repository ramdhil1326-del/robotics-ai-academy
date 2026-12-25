package com.robotech.academy.repository;

import com.robotech.academy.domain.Student;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * CRUD and lookup queries for {@link Student}, backed by Hibernate ORM.
 * Keeps the same method names/semantics as the former Spring Data interfaces
 * so the services need no changes beyond the annotations.
 */
@ApplicationScoped
public class StudentRepository {

    @Inject
    EntityManager em;

    public Student save(Student student) {
        em.persist(student);
        return student;
    }

    public Optional<Student> findByEmail(String email) {
        return em.createQuery("select s from Student s where s.email = :email", Student.class)
                .setParameter("email", email)
                .getResultList()
                .stream()
                .findFirst();
    }

    public boolean existsByEmail(String email) {
        return em.createQuery("select count(s) from Student s where s.email = :email", Long.class)
                .setParameter("email", email)
                .getSingleResult() > 0;
    }

    public Optional<Student> findById(Long id) {
        return Optional.ofNullable(em.find(Student.class, id));
    }

    @Transactional
    public void deleteAll() {
        em.createQuery("delete from Student").executeUpdate();
    }

    public List<Student> findAll() {
        return em.createQuery("select s from Student s", Student.class).getResultList();
    }
}
