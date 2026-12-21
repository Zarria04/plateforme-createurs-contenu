package ma.emsi.creatorplatform.dao;

import jakarta.persistence.EntityManager;
import ma.emsi.creatorplatform.model.Payment;
import ma.emsi.creatorplatform.model.PaymentStatus;
import ma.emsi.creatorplatform.model.PaymentType;
import ma.emsi.creatorplatform.model.User;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class PaymentDao extends GenericDao<Payment> {

    public PaymentDao(EntityManager em) {
        super(em, Payment.class);
    }

    public List<Payment> findByPayer(User payer) {
        return em.createQuery("SELECT p FROM Payment p WHERE p.payer = :u ORDER BY p.paidAt DESC", Payment.class)
                .setParameter("u", payer).getResultList();
    }

    public List<Payment> findCompletedByBeneficiary(User creator) {
        return em.createQuery("SELECT p FROM Payment p WHERE p.beneficiary = :u AND p.status = :st ORDER BY p.paidAt DESC", Payment.class)
                .setParameter("u", creator).setParameter("st", PaymentStatus.COMPLETED).getResultList();
    }

    public List<Payment> findCompletedSince(LocalDateTime since) {
        return em.createQuery("SELECT p FROM Payment p WHERE p.status = :st AND p.paidAt >= :since", Payment.class)
                .setParameter("st", PaymentStatus.COMPLETED).setParameter("since", since).getResultList();
    }

    /** Filtres de l'ecran "Transactions" de l'administrateur. */
    public List<Payment> search(PaymentType type, PaymentStatus status, LocalDateTime from, LocalDateTime to, String user) {
        String q = user == null ? "" : user.trim().toLowerCase();
        return em.createQuery("SELECT p FROM Payment p LEFT JOIN p.payer pa JOIN p.beneficiary b WHERE "
                        + "(:type IS NULL OR p.type = :type) AND (:status IS NULL OR p.status = :status) "
                        + "AND (:from IS NULL OR p.paidAt >= :from) AND (:to IS NULL OR p.paidAt < :to) "
                        + "AND (:q = '' OR LOWER(b.username) LIKE :like OR LOWER(pa.username) LIKE :like) "
                        + "ORDER BY p.paidAt DESC", Payment.class)
                .setParameter("type", type).setParameter("status", status)
                .setParameter("from", from).setParameter("to", to)
                .setParameter("q", q).setParameter("like", "%" + q + "%")
                .getResultList();
    }

    public BigDecimal sumAmountCompleted() {
        return orZero(em.createQuery("SELECT SUM(p.amount) FROM Payment p WHERE p.status = :st", BigDecimal.class)
                .setParameter("st", PaymentStatus.COMPLETED).getSingleResult());
    }

    public BigDecimal sumCommissionCompleted() {
        return orZero(em.createQuery("SELECT SUM(p.commission) FROM Payment p WHERE p.status = :st", BigDecimal.class)
                .setParameter("st", PaymentStatus.COMPLETED).getSingleResult());
    }

    public long countByPayer(User u) {
        return em.createQuery("SELECT COUNT(p) FROM Payment p WHERE p.payer = :u OR p.beneficiary = :u", Long.class)
                .setParameter("u", u).getSingleResult();
    }

    private static BigDecimal orZero(BigDecimal v) {
        return v == null ? BigDecimal.ZERO : v;
    }
}
