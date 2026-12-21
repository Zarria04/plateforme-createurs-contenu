package ma.emsi.creatorplatform.service;

import ma.emsi.creatorplatform.dao.*;
import ma.emsi.creatorplatform.exception.BusinessException;
import ma.emsi.creatorplatform.exception.NotFoundException;
import ma.emsi.creatorplatform.model.Role;
import ma.emsi.creatorplatform.model.User;
import ma.emsi.creatorplatform.util.JpaUtil;
import ma.emsi.creatorplatform.util.PasswordHasher;
import ma.emsi.creatorplatform.util.ValidationUtil;

import java.util.List;
import java.util.logging.Logger;

/** Gestion des utilisateurs par l'administrateur (CRUD). */
public class UserService {

    private static final Logger LOG = Logger.getLogger(UserService.class.getName());

    public List<User> search(String query, Role role) {
        return JpaUtil.read(em -> new UserDao(em).search(query, role));
    }

    public List<User> searchCreators(String query) {
        return JpaUtil.read(em -> new UserDao(em).searchCreators(query));
    }

    public User get(Long id) {
        return JpaUtil.read(em -> new UserDao(em).findById(id))
                .orElseThrow(() -> new NotFoundException("Utilisateur introuvable."));
    }

    public User getActiveCreator(Long id) {
        User u = get(id);
        if (!u.isCreator() || !u.isActive()) {
            throw new NotFoundException("Createur introuvable.");
        }
        return u;
    }

    public User create(String username, String email, String password, Role role, String bio, boolean active) {
        AuthService.checkPassword(password, null);
        User user = new User(AuthService.trim(username), AuthService.trim(email), PasswordHasher.hash(password), role);
        user.setBio(bio == null || bio.isBlank() ? null : bio.trim());
        user.setActive(active);
        ValidationUtil.validate(user);
        User saved = JpaUtil.inTransaction(em -> {
            UserDao dao = new UserDao(em);
            AuthService.checkUnique(dao, user.getUsername(), user.getEmail(), null);
            return dao.save(user);
        });
        LOG.info("Administrateur : creation de l'utilisateur " + saved.getUsername());
        return saved;
    }

    public User update(Long actorId, Long id, String username, String email, Role role, String bio,
                       boolean active, String newPassword) {
        return JpaUtil.inTransaction(em -> {
            UserDao dao = new UserDao(em);
            User user = dao.findById(id).orElseThrow(() -> new NotFoundException("Utilisateur introuvable."));
            if (id.equals(actorId) && (role != Role.ADMIN || !active)) {
                throw new BusinessException("Vous ne pouvez pas retirer votre propre role administrateur ni desactiver votre compte.");
            }
            AuthService.checkUnique(dao, AuthService.trim(username), AuthService.trim(email), id);
            user.setUsername(AuthService.trim(username));
            user.setEmail(AuthService.trim(email));
            user.setRole(role);
            user.setBio(bio == null || bio.isBlank() ? null : bio.trim());
            user.setActive(active);
            if (newPassword != null && !newPassword.isBlank()) {
                AuthService.checkPassword(newPassword, null);
                user.setPasswordHash(PasswordHasher.hash(newPassword));
            }
            ValidationUtil.validate(user);
            LOG.info("Administrateur : mise a jour de l'utilisateur " + user.getUsername());
            return user;
        });
    }

    /**
     * Regle metier : un utilisateur ayant un historique financier (paiements, abonnements)
     * ou des contenus ne peut pas etre supprime ; il doit etre desactive pour conserver la tracabilite.
     */
    public void delete(Long actorId, Long id) {
        if (id.equals(actorId)) {
            throw new BusinessException("Vous ne pouvez pas supprimer votre propre compte.");
        }
        JpaUtil.runInTransaction(em -> {
            UserDao dao = new UserDao(em);
            User user = dao.findById(id).orElseThrow(() -> new NotFoundException("Utilisateur introuvable."));
            long payments = new PaymentDao(em).countByPayer(user);
            long subscriptions = new SubscriptionDao(em).findByFan(user).size()
                    + new SubscriptionDao(em).findByCreator(user).size();
            long contents = new ContentDao(em).countByCreator(user);
            if (payments > 0 || subscriptions > 0 || contents > 0) {
                throw new BusinessException("Cet utilisateur possede un historique (paiements, abonnements ou contenus) : "
                        + "desactivez-le plutot que de le supprimer.");
            }
            em.createQuery("DELETE FROM Comment c WHERE c.author = :u").setParameter("u", user).executeUpdate();
            em.createQuery("UPDATE ContentView v SET v.viewer = null WHERE v.viewer = :u").setParameter("u", user).executeUpdate();
            em.createQuery("DELETE FROM SubscriptionPlan p WHERE p.creator = :u").setParameter("u", user).executeUpdate();
            dao.delete(user);
            LOG.info("Administrateur : suppression de l'utilisateur " + user.getUsername());
        });
    }
}
