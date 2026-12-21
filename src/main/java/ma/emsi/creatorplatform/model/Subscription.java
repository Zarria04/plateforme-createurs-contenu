package ma.emsi.creatorplatform.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.Objects;

/** Abonnement d'un fan a un plan. Duree : un mois, renouvelable. */
@Entity
@Table(name = "subscriptions")
public class Subscription {

    /** Duree d'une periode d'abonnement, en mois. */
    public static final int PERIOD_MONTHS = 1;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @NotNull
    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SubscriptionStatus status;

    @NotNull
    @ManyToOne(optional = false)
    @JoinColumn(name = "fan_id", nullable = false)
    private User fan;

    @NotNull
    @ManyToOne(optional = false)
    @JoinColumn(name = "plan_id", nullable = false)
    private SubscriptionPlan plan;

    public Subscription() {
    }

    public Subscription(User fan, SubscriptionPlan plan, LocalDate startDate) {
        this.fan = fan;
        this.plan = plan;
        this.startDate = startDate;
        this.endDate = startDate.plusMonths(PERIOD_MONTHS);
        this.status = SubscriptionStatus.ACTIVE;
    }

    /** Actif si le statut est ACTIVE et que la date de fin n'est pas depassee. */
    public boolean isActive() {
        return isActiveOn(LocalDate.now());
    }

    public boolean isActiveOn(LocalDate day) {
        return status == SubscriptionStatus.ACTIVE && !day.isAfter(endDate);
    }

    /**
     * Renouvelle l'abonnement pour une periode.
     * S'il est encore actif, la periode est ajoutee a la date de fin ;
     * sinon une nouvelle periode demarre aujourd'hui.
     */
    public void renew() {
        renewOn(LocalDate.now());
    }

    public void renewOn(LocalDate today) {
        if (isActiveOn(today)) {
            endDate = endDate.plusMonths(PERIOD_MONTHS);
        } else {
            startDate = today;
            endDate = today.plusMonths(PERIOD_MONTHS);
        }
        status = SubscriptionStatus.ACTIVE;
    }

    /** Annule l'abonnement : l'acces au contenu premium cesse immediatement. */
    public void cancel() {
        if (status == SubscriptionStatus.CANCELLED) {
            throw new IllegalStateException("Cet abonnement est deja annule.");
        }
        status = SubscriptionStatus.CANCELLED;
    }

    /** Passe l'abonnement a EXPIRED si sa date de fin est depassee. */
    public boolean expireIfOverdue(LocalDate today) {
        if (status == SubscriptionStatus.ACTIVE && today.isAfter(endDate)) {
            status = SubscriptionStatus.EXPIRED;
            return true;
        }
        return false;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public SubscriptionStatus getStatus() { return status; }
    public void setStatus(SubscriptionStatus status) { this.status = status; }
    public User getFan() { return fan; }
    public void setFan(User fan) { this.fan = fan; }
    public SubscriptionPlan getPlan() { return plan; }
    public void setPlan(SubscriptionPlan plan) { this.plan = plan; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Subscription other)) return false;
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
