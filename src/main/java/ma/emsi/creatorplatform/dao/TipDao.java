package ma.emsi.creatorplatform.dao;

import jakarta.persistence.EntityManager;
import ma.emsi.creatorplatform.model.Tip;
import ma.emsi.creatorplatform.model.User;

import java.util.List;

public class TipDao extends GenericDao<Tip> {

    public TipDao(EntityManager em) {
        super(em, Tip.class);
    }

    public List<Tip> findByCreator(User creator, int limit) {
        return em.createQuery("SELECT t FROM Tip t WHERE t.creator = :c ORDER BY t.sentAt DESC", Tip.class)
                .setParameter("c", creator).setMaxResults(limit).getResultList();
    }
}
