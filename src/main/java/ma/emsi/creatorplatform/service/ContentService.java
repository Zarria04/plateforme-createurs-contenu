package ma.emsi.creatorplatform.service;

import ma.emsi.creatorplatform.dao.*;
import ma.emsi.creatorplatform.exception.AccessDeniedException;
import ma.emsi.creatorplatform.exception.BusinessException;
import ma.emsi.creatorplatform.exception.NotFoundException;
import ma.emsi.creatorplatform.model.*;
import ma.emsi.creatorplatform.util.JpaUtil;
import ma.emsi.creatorplatform.util.ValidationUtil;

import java.util.List;
import java.util.logging.Logger;

/** Gestion des contenus (CRUD createur), consultation, commentaires et moderation. */
public class ContentService {

    private static final Logger LOG = Logger.getLogger(ContentService.class.getName());

    public List<Content> listForCreator(User creator, String query, ContentType type) {
        return JpaUtil.read(em -> new ContentDao(em).findByCreator(creator, query, type));
    }

    public List<Content> latest(int limit) {
        return JpaUtil.read(em -> new ContentDao(em).findLatest(limit));
    }

    public Content get(Long id) {
        return JpaUtil.read(em -> new ContentDao(em).findById(id))
                .orElseThrow(() -> new NotFoundException("Contenu introuvable."));
    }

    /** Contenu appartenant au createur connecte (sinon acces refuse). */
    public Content getOwned(User creator, Long id) {
        Content c = get(id);
        if (!c.getCreator().equals(creator)) {
            throw new AccessDeniedException("Ce contenu ne vous appartient pas.");
        }
        return c;
    }

    public Content save(User creator, Long id, String title, String description, ContentType type,
                        Visibility visibility, int minTierLevel, String filePath) {
        return JpaUtil.inTransaction(em -> {
            ContentDao dao = new ContentDao(em);
            Content c;
            if (id == null) {
                c = new Content();
                c.setCreator(em.getReference(User.class, creator.getId()));
            } else {
                c = dao.findById(id).orElseThrow(() -> new NotFoundException("Contenu introuvable."));
                if (!c.getCreator().equals(creator)) {
                    throw new AccessDeniedException("Ce contenu ne vous appartient pas.");
                }
            }
            c.setTitle(title == null ? null : title.trim());
            c.setDescription(description);
            c.setType(type);
            c.setVisibility(visibility);
            c.setFilePath(filePath == null || filePath.isBlank() ? null : filePath.trim());
            if (visibility == Visibility.PREMIUM) {
                if (minTierLevel < 1) {
                    throw new BusinessException("Un contenu premium doit exiger un niveau d'abonnement d'au moins 1.");
                }
                boolean tierOffered = new SubscriptionPlanDao(em).findByCreator(creator, true).stream()
                        .anyMatch(p -> p.getTierLevel() >= minTierLevel);
                if (!tierOffered) {
                    throw new BusinessException("Aucun de vos plans actifs n'atteint le niveau " + minTierLevel
                            + " : creez d'abord un plan de ce niveau pour que vos fans puissent acceder a ce contenu.");
                }
                c.setMinTierLevel(minTierLevel);
            } else {
                c.setMinTierLevel(0);
            }
            if (c.getId() == null && c.getPublishedAt() == null) {
                c.setPublishedAt(java.time.LocalDateTime.now());
            }
            ValidationUtil.validate(c);
            if (id == null) {
                dao.save(c);
                LOG.info("Contenu publie par " + creator.getUsername() + " : " + c.getTitle());
            }
            return c;
        });
    }

    /** Suppression par le proprietaire ou un administrateur (commentaires et vues supprimes aussi). */
    public void delete(User actor, Long id) {
        JpaUtil.runInTransaction(em -> {
            ContentDao dao = new ContentDao(em);
            Content c = dao.findById(id).orElseThrow(() -> new NotFoundException("Contenu introuvable."));
            if (!actor.isAdmin() && !c.getCreator().equals(actor)) {
                throw new AccessDeniedException("Vous ne pouvez pas supprimer ce contenu.");
            }
            new CommentDao(em).deleteByContent(c);
            new ContentViewDao(em).deleteByContent(c);
            dao.delete(c);
            LOG.info("Contenu supprime par " + actor.getUsername() + " : " + c.getTitle());
        });
    }

    /** Consultation : verifie l'acces, enregistre la vue (hors proprietaire) et charge les commentaires. */
    public ContentPage view(Long contentId, User viewer) {
        return JpaUtil.inTransaction(em -> {
            Content c = new ContentDao(em).findById(contentId).orElseThrow(() -> new NotFoundException("Contenu introuvable."));
            if (!c.getCreator().isActive() && (viewer == null || !viewer.isAdmin())) {
                throw new NotFoundException("Contenu introuvable.");
            }
            List<Subscription> subs = viewer == null ? List.of() : new SubscriptionDao(em).findByFan(viewer);
            boolean accessible = c.isAccessibleBy(viewer, subs);
            if (accessible && (viewer == null || !viewer.equals(c.getCreator()))) {
                new ContentViewDao(em).save(new ContentView(c,
                        viewer == null ? null : em.getReference(User.class, viewer.getId())));
            }
            List<Comment> comments = accessible ? new CommentDao(em).findByContent(c) : List.of();
            List<SubscriptionPlan> plans = accessible ? List.of()
                    : new SubscriptionPlanDao(em).findByCreator(c.getCreator(), true).stream()
                    .filter(p -> p.getTierLevel() >= c.getMinTierLevel()).toList();
            long views = new ContentViewDao(em).countByContent(c);
            return new ContentPage(c, accessible, comments, plans, views);
        });
    }

    public void addComment(User author, Long contentId, String text) {
        JpaUtil.runInTransaction(em -> {
            Content c = new ContentDao(em).findById(contentId).orElseThrow(() -> new NotFoundException("Contenu introuvable."));
            List<Subscription> subs = new SubscriptionDao(em).findByFan(author);
            if (!c.isAccessibleBy(author, subs)) {
                throw new AccessDeniedException("Abonnez-vous pour commenter ce contenu.");
            }
            Comment comment = new Comment();
            comment.setText(text == null ? null : text.trim());
            comment.setAuthor(em.getReference(User.class, author.getId()));
            comment.setContent(c);
            ValidationUtil.validate(comment);
            new CommentDao(em).save(comment);
        });
    }

    /** Suppression d'un commentaire par son auteur, le createur du contenu ou un administrateur. */
    public Long deleteComment(User actor, Long commentId) {
        return JpaUtil.inTransaction(em -> {
            CommentDao dao = new CommentDao(em);
            Comment comment = dao.findById(commentId).orElseThrow(() -> new NotFoundException("Commentaire introuvable."));
            boolean allowed = actor.isAdmin() || comment.getAuthor().equals(actor)
                    || comment.getContent().getCreator().equals(actor);
            if (!allowed) {
                throw new AccessDeniedException("Vous ne pouvez pas supprimer ce commentaire.");
            }
            Long contentId = comment.getContent().getId();
            dao.delete(comment);
            return contentId;
        });
    }

    /** Signalement d'un contenu par un utilisateur connecte. */
    public void report(Long contentId) {
        JpaUtil.runInTransaction(em -> {
            Content c = new ContentDao(em).findById(contentId).orElseThrow(() -> new NotFoundException("Contenu introuvable."));
            c.setFlagged(true);
            LOG.info("Contenu signale : " + c.getId());
        });
    }

    public List<Content> flagged() {
        return JpaUtil.read(em -> new ContentDao(em).findFlagged());
    }

    /** Moderation : l'administrateur valide un contenu signale. */
    public void approve(Long contentId) {
        JpaUtil.runInTransaction(em -> new ContentDao(em).findById(contentId)
                .orElseThrow(() -> new NotFoundException("Contenu introuvable.")).setFlagged(false));
    }

    /** Donnees affichees sur la page d'un contenu. */
    public static class ContentPage {
        private final Content content;
        private final boolean accessible;
        private final List<Comment> comments;
        private final List<SubscriptionPlan> upgradePlans;
        private final long views;

        public ContentPage(Content content, boolean accessible, List<Comment> comments,
                           List<SubscriptionPlan> upgradePlans, long views) {
            this.content = content;
            this.accessible = accessible;
            this.comments = comments;
            this.upgradePlans = upgradePlans;
            this.views = views;
        }

        public Content getContent() { return content; }
        public boolean isAccessible() { return accessible; }
        public List<Comment> getComments() { return comments; }
        public List<SubscriptionPlan> getUpgradePlans() { return upgradePlans; }
        public long getViews() { return views; }
    }
}
