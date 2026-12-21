package ma.emsi.creatorplatform.dao;

import jakarta.persistence.EntityManager;
import ma.emsi.creatorplatform.model.Role;
import ma.emsi.creatorplatform.model.User;

import java.util.List;
import java.util.Optional;

public class UserDao extends GenericDao<User> {

    public UserDao(EntityManager em) {
        super(em, User.class);
    }

    public Optional<User> findByUsernameOrEmail(String login) {
        return em.createQuery("SELECT u FROM User u WHERE LOWER(u.username) = :l OR LOWER(u.email) = :l", User.class)
                .setParameter("l", login.trim().toLowerCase())
                .getResultStream().findFirst();
    }

    public boolean usernameExists(String username, Long excludeId) {
        return em.createQuery("SELECT COUNT(u) FROM User u WHERE LOWER(u.username) = :v AND (:id IS NULL OR u.id <> :id)", Long.class)
                .setParameter("v", username.trim().toLowerCase()).setParameter("id", excludeId)
                .getSingleResult() > 0;
    }

    public boolean emailExists(String email, Long excludeId) {
        return em.createQuery("SELECT COUNT(u) FROM User u WHERE LOWER(u.email) = :v AND (:id IS NULL OR u.id <> :id)", Long.class)
                .setParameter("v", email.trim().toLowerCase()).setParameter("id", excludeId)
                .getSingleResult() > 0;
    }

    /** Recherche multicritere pour l'administration. */
    public List<User> search(String query, Role role) {
        String q = query == null ? "" : query.trim().toLowerCase();
        return em.createQuery("SELECT u FROM User u WHERE (:q = '' OR LOWER(u.username) LIKE :like OR LOWER(u.email) LIKE :like) "
                        + "AND (:role IS NULL OR u.role = :role) ORDER BY u.createdAt DESC", User.class)
                .setParameter("q", q).setParameter("like", "%" + q + "%").setParameter("role", role)
                .getResultList();
    }

    /** Createurs actifs, filtres par nom. */
    public List<User> searchCreators(String query) {
        String q = query == null ? "" : query.trim().toLowerCase();
        return em.createQuery("SELECT u FROM User u WHERE u.role = :role AND u.active = true "
                        + "AND (:q = '' OR LOWER(u.username) LIKE :like OR LOWER(u.bio) LIKE :like) ORDER BY u.username", User.class)
                .setParameter("role", Role.CREATOR).setParameter("q", q).setParameter("like", "%" + q + "%")
                .getResultList();
    }

    public long countByRole(Role role) {
        return em.createQuery("SELECT COUNT(u) FROM User u WHERE u.role = :r", Long.class)
                .setParameter("r", role).getSingleResult();
    }
}
