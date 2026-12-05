package com.auto.telemedicine.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.util.List;

// Common database operations for any entity.
// T = the entity (Patient, Medecin...), ID = the type of its id (Long, Integer).
// Each repository extends this class, e.g. PatientRepository extends GenericRepository<Patient, Long>.
public abstract class GenericRepository<T, ID> {

    // WildFly gives us the EntityManager linked to persistence unit telemedicinePU
    @PersistenceContext(unitName = "telemedicinePU")
    protected EntityManager em;

    private final Class<T> entityClass;

    protected GenericRepository(Class<T> entityClass) {
        this.entityClass = entityClass;
    }

    public T findById(ID id) {
        return em.find(entityClass, id);
    }

    public List<T> findAll() {
        String jpql = "SELECT e FROM " + entityClass.getSimpleName() + " e";
        return em.createQuery(jpql, entityClass).getResultList();
    }

    public long count() {
        String jpql = "SELECT COUNT(e) FROM " + entityClass.getSimpleName() + " e";
        return em.createQuery(jpql, Long.class).getSingleResult();
    }

    // Saves a new entity (INSERT)
    public T create(T entity) {
        em.persist(entity);
        return entity;
    }

    // Saves the changes of an existing entity (UPDATE)
    public T update(T entity) {
        return em.merge(entity);
    }

    public void delete(ID id) {
        T entity = em.find(entityClass, id);
        if (entity != null) {
            em.remove(entity);
        }
    }
}
