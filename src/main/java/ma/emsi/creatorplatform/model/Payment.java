package ma.emsi.creatorplatform.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Paiement lie a un abonnement (souscription ou renouvellement) ou a un pourboire.
 * La plateforme preleve une commission ; le createur recoit le reste.
 */
@Entity
@Table(name = "payments")
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @DecimalMin("0.01")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    @NotNull
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal commission = BigDecimal.ZERO;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PaymentType type;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PaymentStatus status = PaymentStatus.PENDING;

    @Column(name = "paid_at")
    private LocalDateTime paidAt;

    /** Payeur (fan). Null si le compte a ete supprime. */
    @ManyToOne
    @JoinColumn(name = "payer_id")
    private User payer;

    /** Createur beneficiaire. */
    @NotNull
    @ManyToOne(optional = false)
    @JoinColumn(name = "beneficiary_id", nullable = false)
    private User beneficiary;

    /** Abonnement concerne (paiements de type SUBSCRIPTION). */
    @ManyToOne
    @JoinColumn(name = "subscription_id")
    private Subscription subscription;

    /** Pourboire concerne (paiements de type TIP). */
    @OneToOne
    @JoinColumn(name = "tip_id", unique = true)
    private Tip tip;

    /**
     * Calcule la commission a partir d'un taux (ex. 0.15 pour 15 %), arrondie au centime.
     */
    public void applyCommissionRate(BigDecimal rate) {
        if (rate == null || rate.signum() < 0 || rate.compareTo(BigDecimal.ONE) > 0) {
            throw new IllegalArgumentException("Taux de commission invalide : " + rate);
        }
        this.commission = amount.multiply(rate).setScale(2, RoundingMode.HALF_UP);
    }

    /** Part revenant au createur : montant - commission. */
    public BigDecimal computeCreatorShare() {
        return amount.subtract(commission).setScale(2, RoundingMode.HALF_UP);
    }

    public void markCompleted() {
        this.status = PaymentStatus.COMPLETED;
        this.paidAt = LocalDateTime.now();
    }

    public void markFailed() {
        this.status = PaymentStatus.FAILED;
        this.paidAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public BigDecimal getCommission() { return commission; }
    public void setCommission(BigDecimal commission) { this.commission = commission; }
    public PaymentType getType() { return type; }
    public void setType(PaymentType type) { this.type = type; }
    public PaymentStatus getStatus() { return status; }
    public void setStatus(PaymentStatus status) { this.status = status; }
    public LocalDateTime getPaidAt() { return paidAt; }
    public void setPaidAt(LocalDateTime paidAt) { this.paidAt = paidAt; }
    public User getPayer() { return payer; }
    public void setPayer(User payer) { this.payer = payer; }
    public User getBeneficiary() { return beneficiary; }
    public void setBeneficiary(User beneficiary) { this.beneficiary = beneficiary; }
    public Subscription getSubscription() { return subscription; }
    public void setSubscription(Subscription subscription) { this.subscription = subscription; }
    public Tip getTip() { return tip; }
    public void setTip(Tip tip) { this.tip = tip; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Payment other)) return false;
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
