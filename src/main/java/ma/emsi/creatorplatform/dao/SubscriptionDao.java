package ma.emsi.creatorplatform.dao;

import jakarta.persistence.EntityManager;
import ma.emsi.creatorplatform.model.Subscription;
import ma.emsi.creatorplatform.model.SubscriptionPlan;
import ma.emsi.creatorplatform.model.SubscriptionStatus;
import ma.emsi.creatorplatform.model.User;

import java.time.LocalDate;
import java.util.List;

public class SubscriptionDao extends GenericDao<Subscription> {

    public SubscriptionDao(EntityManager em) {
        super(em, Subscription.class);
    }

    public List<Subscription> findByFan(User fan) {
        return em.createQuery("SELECT s FROM Subscription s WHERE s.fan = :f ORDER BY s.startDate DESC", Subscription.class)
                .setParameter("f", fan).getResultList();
    }

    public List<Subscription> findByCreator(User creator) {
        return em.createQuery("SELECT s FROM Subscription s WHERE s.plan.creator = :c ORDER BY s.startDate DESC", Subscription.class)
                .setParameter("c", creator).getResultList();
    }

    /** Abonnements actifs (statut ACTIVE et date de fin non depassee) d'un fan pour un plan. */
    public long countActive(User fan, SubscriptionPlan plan) {
        return em.createQuery("SELECT COUNT(s) FROM Subscription s WHERE s.fan = :f AND s.plan = :p "
                        + "AND s.status = :st AND s.endDate >= :today", Long.class)
                .setParameter("f", fan).setParameter("p", plan)
                .setParameter("st", SubscriptionStatus.ACTIVE).setParameter("today", LocalDate.now())
                .getSingleResult();
    }

    public long countActiveSubscribers(User creator) {
        return em.createQuery("SELECT COUNT(DISTINCT s.fan) FROM Subscription s WHERE s.plan.creator = :c "
                        + "AND s.status = :st AND s.endDate >= :today", Long.class)
                .setParameter("c", creator).setParameter("st", SubscriptionStatus.ACTIVE)
                .setParameter("today", LocalDate.now()).getSingleResult();
    }

    public long countByPlan(SubscriptionPlan plan) {
        return em.createQuery("SELECT COUNT(s) FROM Subscription s WHERE s.plan = :p", Long.class)
                .setParameter("p", plan).getSingleResult();
    }

    public long countAllActive() {
        return em.createQuery("SELECT COUNT(s) FROM Subscription s WHERE s.status = :st AND s.endDate >= :today", Long.class)
                .setParameter("st", SubscriptionStatus.ACTIVE).setParameter("today", LocalDate.now()).getSingleResult();
    }

    /** Passe a EXPIRED tous les abonnements dont la date de fin est depassee. */
    public int expireOverdue(LocalDate today) {
        return em.createQuery("UPDATE Subscription s SET s.status = :expired WHERE s.status = :active AND s.endDate < :today")
                .setParameter("expired", SubscriptionStatus.EXPIRED).setParameter("active", SubscriptionStatus.ACTIVE)
                .setParameter("today", today).executeUpdate();
    }
}
