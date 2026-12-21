package ma.emsi.creatorplatform.dao;

import jakarta.persistence.EntityManager;
import ma.emsi.creatorplatform.model.Content;
import ma.emsi.creatorplatform.model.ContentType;
import ma.emsi.creatorplatform.model.User;

import java.util.List;

public class ContentDao extends GenericDao<Content> {

    public ContentDao(EntityManager em) {
        super(em, Content.class);
    }

    public List<Content> findByCreator(User creator, String query, ContentType type) {
        String q = query == null ? "" : query.trim().toLowerCase();
        return em.createQuery("SELECT c FROM Content c WHERE c.creator = :cr "
                        + "AND (:q = '' OR LOWER(c.title) LIKE :like) AND (:t IS NULL OR c.type = :t) "
                        + "ORDER BY c.publishedAt DESC", Content.class)
                .setParameter("cr", creator).setParameter("q", q).setParameter("like", "%" + q + "%")
                .setParameter("t", type).getResultList();
    }

    public List<Content> findLatest(int limit) {
        return em.createQuery("SELECT c FROM Content c WHERE c.creator.active = true ORDER BY c.publishedAt DESC", Content.class)
                .setMaxResults(limit).getResultList();
    }

    public List<Content> findFlagged() {
        return em.createQuery("SELECT c FROM Content c WHERE c.flagged = true ORDER BY c.publishedAt DESC", Content.class)
                .getResultList();
    }

    public long countByCreator(User creator) {
        return em.createQuery("SELECT COUNT(c) FROM Content c WHERE c.creator = :cr", Long.class)
                .setParameter("cr", creator).getSingleResult();
    }

    public long countFlagged() {
        return em.createQuery("SELECT COUNT(c) FROM Content c WHERE c.flagged = true", Long.class).getSingleResult();
    }
}
