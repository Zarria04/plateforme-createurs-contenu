package ma.emsi.creatorplatform.dao;

import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.Optional;

/**
 * DAO generique JPA : operations CRUD communes a toutes les entites.
 * L'EntityManager (et donc la transaction) est fourni par la couche service.
 */
public abstract class GenericDao<T> {

    protected final EntityManager em;
    private final Class<T> type;

    protected GenericDao(EntityManager em, Class<T> type) {
        this.em = em;
        this.type = type;
    }

    public Optional<T> findById(Long id) {
        if (id == null) return Optional.empty();
        return Optional.ofNullable(em.find(type, id));
    }

    public List<T> findAll() {
        return em.createQuery("SELECT e FROM " + type.getSimpleName() + " e ORDER BY e.id", type).getResultList();
    }

    public long count() {
        return em.createQuery("SELECT COUNT(e) FROM " + type.getSimpleName() + " e", Long.class).getSingleResult();
    }

    public T save(T entity) {
        em.persist(entity);
        return entity;
    }

    public T update(T entity) {
        return em.merge(entity);
    }

    public void delete(T entity) {
        em.remove(em.contains(entity) ? entity : em.merge(entity));
    }
}
