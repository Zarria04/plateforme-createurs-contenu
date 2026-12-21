package ma.emsi.creatorplatform.service;

import ma.emsi.creatorplatform.dao.SubscriptionDao;
import ma.emsi.creatorplatform.dao.SubscriptionPlanDao;
import ma.emsi.creatorplatform.exception.AccessDeniedException;
import ma.emsi.creatorplatform.exception.BusinessException;
import ma.emsi.creatorplatform.exception.NotFoundException;
import ma.emsi.creatorplatform.model.SubscriptionPlan;
import ma.emsi.creatorplatform.model.User;
import ma.emsi.creatorplatform.util.JpaUtil;
import ma.emsi.creatorplatform.util.ValidationUtil;

import java.math.BigDecimal;
import java.util.List;

/** Gestion des plans d'abonnement d'un createur (CRUD). */
public class PlanService {

    public List<SubscriptionPlan> listForCreator(User creator, boolean activeOnly) {
        return JpaUtil.read(em -> new SubscriptionPlanDao(em).findByCreator(creator, activeOnly));
    }

    public SubscriptionPlan get(Long id) {
        return JpaUtil.read(em -> new SubscriptionPlanDao(em).findById(id))
                .orElseThrow(() -> new NotFoundException("Plan introuvable."));
    }

    public SubscriptionPlan getOwned(User creator, Long id) {
        SubscriptionPlan p = get(id);
        if (!p.getCreator().equals(creator)) {
            throw new AccessDeniedException("Ce plan ne vous appartient pas.");
        }
        return p;
    }

    /**
     * Cree ou modifie un plan. Regle : un createur ne peut avoir qu'un seul plan actif par niveau.
     */
    public SubscriptionPlan save(User creator, Long id, String name, BigDecimal price, int tierLevel, String benefits) {
        return JpaUtil.inTransaction(em -> {
            SubscriptionPlanDao dao = new SubscriptionPlanDao(em);
            SubscriptionPlan plan;
            if (id == null) {
                plan = new SubscriptionPlan();
                plan.setCreator(em.getReference(User.class, creator.getId()));
            } else {
                plan = dao.findById(id).orElseThrow(() -> new NotFoundException("Plan introuvable."));
                if (!plan.getCreator().equals(creator)) {
                    throw new AccessDeniedException("Ce plan ne vous appartient pas.");
                }
            }
            if (dao.tierExists(creator, tierLevel, id)) {
                throw new BusinessException("Vous avez deja un plan actif de niveau " + tierLevel + ".");
            }
            plan.setName(name == null ? null : name.trim());
            plan.setMonthlyPrice(price);
            plan.setTierLevel(tierLevel);
            plan.setBenefits(benefits == null || benefits.isBlank() ? null : benefits.trim());
            ValidationUtil.validate(plan);
            if (id == null) {
                dao.save(plan);
            }
            return plan;
        });
    }

    /**
     * Suppression : si le plan a deja des abonnements, il est archive (il reste dans l'historique
     * mais n'accepte plus de nouveaux abonnes) ; sinon il est supprime.
     *
     * @return true si supprime, false si archive
     */
    public boolean delete(User creator, Long id) {
        return JpaUtil.inTransaction(em -> {
            SubscriptionPlanDao dao = new SubscriptionPlanDao(em);
            SubscriptionPlan plan = dao.findById(id).orElseThrow(() -> new NotFoundException("Plan introuvable."));
            if (!plan.getCreator().equals(creator)) {
                throw new AccessDeniedException("Ce plan ne vous appartient pas.");
            }
            if (new SubscriptionDao(em).countByPlan(plan) > 0) {
                plan.setActive(false);
                return false;
            }
            dao.delete(plan);
            return true;
        });
    }
}
