package ma.emsi.creatorplatform.dao;

import jakarta.persistence.EntityManager;
import ma.emsi.creatorplatform.model.Content;
import ma.emsi.creatorplatform.model.ContentView;
import ma.emsi.creatorplatform.model.User;

import java.time.LocalDateTime;
import java.util.List;

public class ContentViewDao extends GenericDao<ContentView> {

    public ContentViewDao(EntityManager em) {
        super(em, ContentView.class);
    }

    public long countByContent(Content content) {
        return em.createQuery("SELECT COUNT(v) FROM ContentView v WHERE v.content = :c", Long.class)
                .setParameter("c", content).getSingleResult();
    }

    public long countByCreator(User creator) {
        return em.createQuery("SELECT COUNT(v) FROM ContentView v WHERE v.content.creator = :c", Long.class)
                .setParameter("c", creator).getSingleResult();
    }

    /** Dates des vues recentes d'un createur (agregation par jour faite en Java, portable MySQL/H2). */
    public List<LocalDateTime> viewDatesSince(User creator, LocalDateTime since) {
        return em.createQuery("SELECT v.viewedAt FROM ContentView v WHERE v.content.creator = :c AND v.viewedAt >= :s", LocalDateTime.class)
                .setParameter("c", creator).setParameter("s", since).getResultList();
    }

    /** Top contenus par nombre de vues : lignes [id, titre, nombre de vues]. */
    public List<Object[]> topContents(User creator, int limit) {
        return em.createQuery("SELECT c.id, c.title, COUNT(v) FROM ContentView v JOIN v.content c WHERE c.creator = :c "
                        + "GROUP BY c.id, c.title ORDER BY COUNT(v) DESC", Object[].class)
                .setParameter("c", creator).setMaxResults(limit).getResultList();
    }

    public int deleteByContent(Content content) {
        return em.createQuery("DELETE FROM ContentView v WHERE v.content = :c").setParameter("c", content).executeUpdate();
    }
}
