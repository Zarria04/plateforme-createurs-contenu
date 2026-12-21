package ma.emsi.creatorplatform.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Objects;

/**
 * Contenu publie par un createur (article, image, video ou audio).
 * Un contenu PREMIUM n'est accessible qu'aux abonnes actifs d'un niveau suffisant.
 */
@Entity
@Table(name = "contents")
public class Content {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le titre est obligatoire.")
    @Size(max = 150, message = "Le titre ne doit pas depasser 150 caracteres.")
    @Column(nullable = false, length = 150)
    private String title;

    @Size(max = 5000, message = "La description ne doit pas depasser 5000 caracteres.")
    @Column(length = 5000)
    private String description;

    @NotNull(message = "Le type de contenu est obligatoire.")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ContentType type;

    @NotNull(message = "La visibilite est obligatoire.")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Visibility visibility;

    @Min(value = 0, message = "Le niveau minimal doit etre positif.")
    @Max(value = 10, message = "Le niveau minimal ne peut pas depasser 10.")
    @Column(name = "min_tier_level", nullable = false)
    private int minTierLevel;

    @Size(max = 500, message = "Le lien du media ne doit pas depasser 500 caracteres.")
    @Column(name = "file_path", length = 500)
    private String filePath;

    @Column(name = "published_at", nullable = false)
    private LocalDateTime publishedAt;

    @Column(nullable = false)
    private boolean flagged;

    @NotNull
    @ManyToOne(optional = false)
    @JoinColumn(name = "creator_id", nullable = false)
    private User creator;

    @PrePersist
    void onCreate() {
        if (publishedAt == null) {
            publishedAt = LocalDateTime.now();
        }
        if (visibility == Visibility.FREE) {
            minTierLevel = 0;
        }
    }

    /**
     * Regle metier : acces au contenu.
     * <ul>
     *   <li>contenu gratuit : accessible a tous ;</li>
     *   <li>contenu premium : accessible au createur proprietaire, a un administrateur,
     *       ou a un fan possedant un abonnement actif chez ce createur dont le niveau
     *       est superieur ou egal au niveau minimal requis.</li>
     * </ul>
     *
     * @param user                l'utilisateur connecte (null pour un visiteur)
     * @param userSubscriptions   les abonnements de cet utilisateur
     */
    public boolean isAccessibleBy(User user, Collection<Subscription> userSubscriptions) {
        if (visibility == Visibility.FREE) {
            return true;
        }
        if (user == null) {
            return false;
        }
        if (user.isAdmin() || user.equals(creator)) {
            return true;
        }
        if (userSubscriptions == null) {
            return false;
        }
        return userSubscriptions.stream()
                .filter(Subscription::isActive)
                .filter(s -> s.getFan().equals(user))
                .map(Subscription::getPlan)
                .anyMatch(p -> p.getCreator().equals(creator) && p.getTierLevel() >= minTierLevel);
    }

    public boolean isPremium() {
        return visibility == Visibility.PREMIUM;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public ContentType getType() { return type; }
    public void setType(ContentType type) { this.type = type; }
    public Visibility getVisibility() { return visibility; }
    public void setVisibility(Visibility visibility) { this.visibility = visibility; }
    public int getMinTierLevel() { return minTierLevel; }
    public void setMinTierLevel(int minTierLevel) { this.minTierLevel = minTierLevel; }
    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }
    public LocalDateTime getPublishedAt() { return publishedAt; }
    public void setPublishedAt(LocalDateTime publishedAt) { this.publishedAt = publishedAt; }
    public boolean isFlagged() { return flagged; }
    public void setFlagged(boolean flagged) { this.flagged = flagged; }
    public User getCreator() { return creator; }
    public void setCreator(User creator) { this.creator = creator; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Content other)) return false;
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
