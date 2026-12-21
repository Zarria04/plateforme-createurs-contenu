package ma.emsi.creatorplatform.service;

import ma.emsi.creatorplatform.dao.SubscriptionDao;
import ma.emsi.creatorplatform.dao.SubscriptionPlanDao;
import ma.emsi.creatorplatform.exception.AccessDeniedException;
import ma.emsi.creatorplatform.exception.BusinessException;
import ma.emsi.creatorplatform.exception.NotFoundException;
import ma.emsi.creatorplatform.model.*;
import ma.emsi.creatorplatform.util.JpaUtil;

import java.time.LocalDate;
import java.util.List;
import java.util.logging.Logger;

/** Souscription, renouvellement, annulation et expiration des abonnements. */
public class SubscriptionService {

    private static final Logger LOG = Logger.getLogger(SubscriptionService.class.getName());
    private final PaymentService paymentService;

    public SubscriptionService() {
        this(new PaymentService());
    }

    public SubscriptionService(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    public List<Subscription> listForFan(User fan) {
        return JpaUtil.read(em -> new SubscriptionDao(em).findByFan(fan));
    }

    public List<Subscription> listForCreator(User creator) {
        return JpaUtil.read(em -> new SubscriptionDao(em).findByCreator(creator));
    }

    /**
     * Abonne un fan a un plan (cas d'utilisation "S'abonner", qui inclut "Payer").
     * Regles : seul un fan peut s'abonner, le plan doit etre actif, et un fan ne peut
     * pas avoir deux abonnements actifs au meme plan.
     */
    public Subscription subscribe(User fan, Long planId) {
        if (fan == null || !fan.isFan()) {
            throw new AccessDeniedException("Seuls les fans peuvent s'abonner.");
        }
        Result result = JpaUtil.inTransaction(em -> {
            SubscriptionPlan plan = new SubscriptionPlanDao(em).findById(planId)
                    .orElseThrow(() -> new NotFoundException("Plan introuvable."));
            if (!plan.isActive() || !plan.getCreator().isActive()) {
                throw new BusinessException("Ce plan n'accepte plus de nouveaux abonnes.");
            }
            User managedFan = em.find(User.class, fan.getId());
            SubscriptionDao dao = new SubscriptionDao(em);
            if (dao.countActive(managedFan, plan) > 0) {
                throw new BusinessException("Vous avez deja un abonnement actif a ce plan.");
            }
            Payment payment = paymentService.process(em, managedFan, plan.getCreator(), plan.getMonthlyPrice(), PaymentType.SUBSCRIPTION);
            if (payment.getStatus() != PaymentStatus.COMPLETED) {
                return new Result(null, payment);
            }
            Subscription sub = new Subscription(managedFan, plan, LocalDate.now());
            dao.save(sub);
            payment.setSubscription(sub);
            LOG.info(fan.getUsername() + " s'abonne au plan " + plan.getName() + " de " + plan.getCreator().getUsername());
            return new Result(sub, payment);
        });
        if (result.subscription == null) {
            throw new BusinessException("Le paiement a ete refuse. L'abonnement n'a pas ete cree.");
        }
        return result.subscription;
    }

    /** Renouvelle un abonnement (nouveau paiement d'une periode). */
    public Subscription renew(User fan, Long subscriptionId) {
        Result result = JpaUtil.inTransaction(em -> {
            Subscription sub = owned(em, fan, subscriptionId);
            SubscriptionPlan plan = sub.getPlan();
            if (!plan.isActive()) {
                throw new BusinessException("Ce plan a ete archive par le createur : il ne peut plus etre renouvele.");
            }
            if (!sub.isActive()) {
                // regle d'unicite : pas de second abonnement actif au meme plan
                if (new SubscriptionDao(em).countActive(sub.getFan(), plan) > 0) {
                    throw new BusinessException("Vous avez deja un abonnement actif a ce plan.");
                }
            }
            Payment payment = paymentService.process(em, sub.getFan(), plan.getCreator(), plan.getMonthlyPrice(), PaymentType.SUBSCRIPTION);
            if (payment.getStatus() != PaymentStatus.COMPLETED) {
                return new Result(null, payment);
            }
            sub.renew();
            payment.setSubscription(sub);
            return new Result(sub, payment);
        });
        if (result.subscription == null) {
            throw new BusinessException("Le paiement a ete refuse. L'abonnement n'a pas ete renouvele.");
        }
        return result.subscription;
    }

    public void cancel(User fan, Long subscriptionId) {
        JpaUtil.runInTransaction(em -> {
            Subscription sub = owned(em, fan, subscriptionId);
            try {
                sub.cancel();
            } catch (IllegalStateException e) {
                throw new BusinessException(e.getMessage());
            }
        });
    }

    /** Tache planifiee : expiration des abonnements dont la date de fin est depassee. */
    public int expireOverdue() {
        int n = JpaUtil.inTransaction(em -> new SubscriptionDao(em).expireOverdue(LocalDate.now()));
        if (n > 0) {
            LOG.info(n + " abonnement(s) passe(s) a EXPIRED");
        }
        return n;
    }

    private static Subscription owned(jakarta.persistence.EntityManager em, User fan, Long id) {
        Subscription sub = new SubscriptionDao(em).findById(id)
                .orElseThrow(() -> new NotFoundException("Abonnement introuvable."));
        if (!sub.getFan().equals(fan)) {
            throw new AccessDeniedException("Cet abonnement ne vous appartient pas.");
        }
        return sub;
    }

    private record Result(Subscription subscription, Payment payment) {
    }
}
