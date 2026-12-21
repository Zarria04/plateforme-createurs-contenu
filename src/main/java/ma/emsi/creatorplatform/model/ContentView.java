package ma.emsi.creatorplatform.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.Objects;

/** Une vue d'un contenu, utilisee pour les statistiques d'audience. */
@Entity
@Table(name = "content_views")
public class ContentView {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "viewed_at", nullable = false)
    private LocalDateTime viewedAt;

    /** Spectateur ; null pour un visiteur non connecte. */
    @ManyToOne
    @JoinColumn(name = "viewer_id")
    private User viewer;

    @NotNull
    @ManyToOne(optional = false)
    @JoinColumn(name = "content_id", nullable = false)
    private Content content;

    public ContentView() {
    }

    public ContentView(Content content, User viewer) {
        this.content = content;
        this.viewer = viewer;
        this.viewedAt = LocalDateTime.now();
    }

    @PrePersist
    void onCreate() {
        if (viewedAt == null) {
            viewedAt = LocalDateTime.now();
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public LocalDateTime getViewedAt() { return viewedAt; }
    public void setViewedAt(LocalDateTime viewedAt) { this.viewedAt = viewedAt; }
    public User getViewer() { return viewer; }
    public void setViewer(User viewer) { this.viewer = viewer; }
    public Content getContent() { return content; }
    public void setContent(Content content) { this.content = content; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ContentView other)) return false;
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
