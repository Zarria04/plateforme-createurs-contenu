package ma.emsi.creatorplatform.service;

import ma.emsi.creatorplatform.dao.TipDao;
import ma.emsi.creatorplatform.dao.UserDao;
import ma.emsi.creatorplatform.exception.AccessDeniedException;
import ma.emsi.creatorplatform.exception.BusinessException;
import ma.emsi.creatorplatform.exception.NotFoundException;
import ma.emsi.creatorplatform.model.*;
import ma.emsi.creatorplatform.util.JpaUtil;
import ma.emsi.creatorplatform.util.ValidationUtil;

import java.math.BigDecimal;
import java.util.List;
import java.util.logging.Logger;

/** Envoi de pourboires (cas d'utilisation "Envoyer un pourboire", qui inclut "Payer"). */
public class TipService {

    private static final Logger LOG = Logger.getLogger(TipService.class.getName());
    private final PaymentService paymentService;

    public TipService() {
        this(new PaymentService());
    }

    public TipService(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    public Tip send(User fan, Long creatorId, BigDecimal amount, String message) {
        if (fan == null || !fan.isFan()) {
            throw new AccessDeniedException("Seuls les fans peuvent envoyer des pourboires.");
        }
        Tip tip = JpaUtil.inTransaction(em -> {
            User creator = new UserDao(em).findById(creatorId)
                    .filter(u -> u.isCreator() && u.isActive())
                    .orElseThrow(() -> new NotFoundException("Createur introuvable."));
            User managedFan = em.find(User.class, fan.getId());
            Tip t = new Tip();
            t.setFan(managedFan);
            t.setCreator(creator);
            t.setAmount(amount);
            t.setMessage(message == null || message.isBlank() ? null : message.trim());
            ValidationUtil.validate(t);
            Payment payment = paymentService.process(em, managedFan, creator, amount, PaymentType.TIP);
            if (payment.getStatus() != PaymentStatus.COMPLETED) {
                return null;
            }
            new TipDao(em).save(t);
            payment.setTip(t);
            LOG.info(fan.getUsername() + " envoie un pourboire de " + amount + " MAD a " + creator.getUsername());
            return t;
        });
        if (tip == null) {
            throw new BusinessException("Le paiement a ete refuse. Le pourboire n'a pas ete envoye.");
        }
        return tip;
    }

    public List<Tip> recentFor(User creator, int limit) {
        return JpaUtil.read(em -> new TipDao(em).findByCreator(creator, limit));
    }
}
