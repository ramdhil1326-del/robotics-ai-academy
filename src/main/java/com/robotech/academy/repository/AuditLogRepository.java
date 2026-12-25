package com.robotech.academy.repository;

import com.robotech.academy.domain.AuditLog;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

/** Append-only audit log backed by Hibernate ORM. */
@ApplicationScoped
public class AuditLogRepository {

    @Inject
    EntityManager em;

    public AuditLog save(AuditLog audit) {
        em.persist(audit);
        return audit;
    }

    @Transactional
    public void deleteAll() {
        em.createQuery("delete from AuditLog").executeUpdate();
    }
}
