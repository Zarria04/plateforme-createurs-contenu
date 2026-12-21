package ma.emsi.creatorplatform.dao;

import jakarta.persistence.EntityManager;
import ma.emsi.creatorplatform.model.SubscriptionPlan;
import ma.emsi.creatorplatform.model.User;

import java.util.List;

public class SubscriptionPlanDao extends GenericDao<SubscriptionPlan> {

    public SubscriptionPlanDao(EntityManager em) {
        super(em, SubscriptionPlan.class);
    }

    public List<SubscriptionPlan> findByCreator(User creator, boolean activeOnly) {
        return em.createQuery("SELECT p FROM SubscriptionPlan p WHERE p.creator = :c AND (:all = true OR p.active = true) "
                        + "ORDER BY p.tierLevel, p.monthlyPrice", SubscriptionPlan.class)
                .setParameter("c", creator).setParameter("all", !activeOnly).getResultList();
    }

    public boolean tierExists(User creator, int tierLevel, Long excludeId) {
        return em.createQuery("SELECT COUNT(p) FROM SubscriptionPlan p WHERE p.creator = :c AND p.tierLevel = :t "
                        + "AND p.active = true AND (:id IS NULL OR p.id <> :id)", Long.class)
                .setParameter("c", creator).setParameter("t", tierLevel).setParameter("id", excludeId)
                .getSingleResult() > 0;
    }
}
