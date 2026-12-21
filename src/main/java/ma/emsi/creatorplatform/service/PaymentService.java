package ma.emsi.creatorplatform.service;

import jakarta.persistence.EntityManager;
import ma.emsi.creatorplatform.dao.PaymentDao;
import ma.emsi.creatorplatform.model.*;
import ma.emsi.creatorplatform.util.AppConfig;
import ma.emsi.creatorplatform.util.JpaUtil;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.logging.Logger;

/** Traitement et historique des paiements. */
public class PaymentService {

    private static final Logger LOG = Logger.getLogger(PaymentService.class.getName());
    private final PaymentGateway gateway;

    public PaymentService() {
        this(new SimulatedPaymentGateway());
    }

    public PaymentService(PaymentGateway gateway) {
        this.gateway = gateway;
    }

    /**
     * Cree un paiement, calcule la commission de la plateforme et le soumet a la passerelle.
     * Le paiement est persiste dans l'EntityManager fourni, quel que soit son resultat.
     */
    Payment process(EntityManager em, User payer, User beneficiary, BigDecimal amount, PaymentType type) {
        Payment payment = new Payment();
        payment.setPayer(payer);
        payment.setBeneficiary(beneficiary);
        payment.setAmount(amount);
        payment.setType(type);
        payment.applyCommissionRate(AppConfig.commissionRate());
        if (gateway.charge(payment)) {
            payment.markCompleted();
        } else {
            payment.markFailed();
            LOG.warning("Paiement refuse par la passerelle : " + amount + " MAD (" + type + ")");
        }
        new PaymentDao(em).save(payment);
        return payment;
    }

    public List<Payment> historyOf(User payer) {
        return JpaUtil.read(em -> new PaymentDao(em).findByPayer(payer));
    }

    public List<Payment> earningsOf(User creator) {
        return JpaUtil.read(em -> new PaymentDao(em).findCompletedByBeneficiary(creator));
    }

    public List<Payment> search(PaymentType type, PaymentStatus status, LocalDate from, LocalDate to, String user) {
        LocalDateTime f = from == null ? null : from.atStartOfDay();
        LocalDateTime t = to == null ? null : to.plusDays(1).atStartOfDay();
        return JpaUtil.read(em -> new PaymentDao(em).search(type, status, f, t, user));
    }
}
