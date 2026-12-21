package ma.emsi.creatorplatform.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/** Pourboire envoye par un fan a un createur. */
@Entity
@Table(name = "tips")
public class Tip {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Le montant est obligatoire.")
    @DecimalMin(value = "5.00", message = "Le pourboire minimum est de 5,00 MAD.")
    @DecimalMax(value = "5000.00", message = "Le pourboire maximum est de 5 000 MAD.")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    @Size(max = 300, message = "Le message ne doit pas depasser 300 caracteres.")
    @Column(length = 300)
    private String message;

    @Column(name = "sent_at", nullable = false)
    private LocalDateTime sentAt;

    /** Expediteur (0..1 dans le diagramme : null si le compte a ete supprime). */
    @ManyToOne
    @JoinColumn(name = "fan_id")
    private User fan;

    @NotNull
    @ManyToOne(optional = false)
    @JoinColumn(name = "creator_id", nullable = false)
    private User creator;

    @PrePersist
    void onCreate() {
        if (sentAt == null) {
            sentAt = LocalDateTime.now();
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public LocalDateTime getSentAt() { return sentAt; }
    public void setSentAt(LocalDateTime sentAt) { this.sentAt = sentAt; }
    public User getFan() { return fan; }
    public void setFan(User fan) { this.fan = fan; }
    public User getCreator() { return creator; }
    public void setCreator(User creator) { this.creator = creator; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Tip other)) return false;
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
