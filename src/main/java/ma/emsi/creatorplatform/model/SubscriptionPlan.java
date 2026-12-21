package ma.emsi.creatorplatform.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.Objects;

/** Plan d'abonnement propose par un createur (ex. Bronze, Argent, Or). */
@Entity
@Table(name = "subscription_plans")
public class SubscriptionPlan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le nom du plan est obligatoire.")
    @Size(max = 80, message = "Le nom du plan ne doit pas depasser 80 caracteres.")
    @Column(nullable = false, length = 80)
    private String name;

    @NotNull(message = "Le prix mensuel est obligatoire.")
    @DecimalMin(value = "1.00", message = "Le prix mensuel doit etre d'au moins 1,00 MAD.")
    @DecimalMax(value = "10000.00", message = "Le prix mensuel ne peut pas depasser 10 000 MAD.")
    @Digits(integer = 8, fraction = 2)
    @Column(name = "monthly_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal monthlyPrice;

    @Min(value = 1, message = "Le niveau doit etre compris entre 1 et 10.")
    @Max(value = 10, message = "Le niveau doit etre compris entre 1 et 10.")
    @Column(name = "tier_level", nullable = false)
    private int tierLevel;

    @Size(max = 1000, message = "Les avantages ne doivent pas depasser 1000 caracteres.")
    @Column(length = 1000)
    private String benefits;

    /** Un plan archive n'accepte plus de nouveaux abonnes mais reste lie a l'historique. */
    @Column(nullable = false)
    private boolean active = true;

    @NotNull
    @ManyToOne(optional = false)
    @JoinColumn(name = "creator_id", nullable = false)
    private User creator;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public BigDecimal getMonthlyPrice() { return monthlyPrice; }
    public void setMonthlyPrice(BigDecimal monthlyPrice) { this.monthlyPrice = monthlyPrice; }
    public int getTierLevel() { return tierLevel; }
    public void setTierLevel(int tierLevel) { this.tierLevel = tierLevel; }
    public String getBenefits() { return benefits; }
    public void setBenefits(String benefits) { this.benefits = benefits; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public User getCreator() { return creator; }
    public void setCreator(User creator) { this.creator = creator; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof SubscriptionPlan other)) return false;
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
