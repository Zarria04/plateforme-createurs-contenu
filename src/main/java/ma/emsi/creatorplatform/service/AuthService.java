package ma.emsi.creatorplatform.service;

import ma.emsi.creatorplatform.dao.UserDao;
import ma.emsi.creatorplatform.exception.BusinessException;
import ma.emsi.creatorplatform.exception.NotFoundException;
import ma.emsi.creatorplatform.model.Role;
import ma.emsi.creatorplatform.model.User;
import ma.emsi.creatorplatform.util.JpaUtil;
import ma.emsi.creatorplatform.util.PasswordHasher;
import ma.emsi.creatorplatform.util.ValidationUtil;

import java.util.logging.Logger;

/** Inscription, connexion et gestion du profil. */
public class AuthService {

    private static final Logger LOG = Logger.getLogger(AuthService.class.getName());
    public static final int MIN_PASSWORD_LENGTH = 8;

    public User register(String username, String email, String password, String confirm, Role role) {
        if (role != Role.FAN && role != Role.CREATOR) {
            throw new BusinessException("Le role choisi n'est pas disponible a l'inscription.");
        }
        checkPassword(password, confirm);
        User user = new User(trim(username), trim(email), PasswordHasher.hash(password), role);
        ValidationUtil.validate(user);
        User saved = JpaUtil.inTransaction(em -> {
            UserDao dao = new UserDao(em);
            checkUnique(dao, user.getUsername(), user.getEmail(), null);
            return dao.save(user);
        });
        LOG.info("Nouvel utilisateur inscrit : " + saved.getUsername() + " (" + role + ")");
        return saved;
    }

    public User login(String login, String password) {
        if (login == null || login.isBlank() || password == null || password.isEmpty()) {
            throw new BusinessException("Veuillez saisir votre identifiant et votre mot de passe.");
        }
        User user = JpaUtil.read(em -> new UserDao(em).findByUsernameOrEmail(login).orElse(null));
        if (user == null || !PasswordHasher.verify(password, user.getPasswordHash())) {
            LOG.warning("Echec de connexion pour : " + login);
            throw new BusinessException("Identifiant ou mot de passe incorrect.");
        }
        if (!user.isActive()) {
            throw new BusinessException("Ce compte a ete desactive. Contactez l'administrateur.");
        }
        LOG.info("Connexion : " + user.getUsername());
        return user;
    }

    public User updateProfile(Long userId, String email, String bio) {
        return JpaUtil.inTransaction(em -> {
            UserDao dao = new UserDao(em);
            User user = dao.findById(userId).orElseThrow(() -> new NotFoundException("Utilisateur introuvable."));
            String newEmail = trim(email);
            if (newEmail != null && dao.emailExists(newEmail, userId)) {
                throw new BusinessException("Cette adresse email est deja utilisee.");
            }
            user.setEmail(newEmail);
            user.setBio(bio == null || bio.isBlank() ? null : bio.trim());
            ValidationUtil.validate(user);
            return user;
        });
    }

    public void changePassword(Long userId, String current, String password, String confirm) {
        checkPassword(password, confirm);
        JpaUtil.runInTransaction(em -> {
            User user = new UserDao(em).findById(userId).orElseThrow(() -> new NotFoundException("Utilisateur introuvable."));
            if (!PasswordHasher.verify(current, user.getPasswordHash())) {
                throw new BusinessException("Le mot de passe actuel est incorrect.");
            }
            user.setPasswordHash(PasswordHasher.hash(password));
        });
    }

    public User reload(Long userId) {
        return JpaUtil.read(em -> new UserDao(em).findById(userId).orElse(null));
    }

    static void checkPassword(String password, String confirm) {
        if (password == null || password.length() < MIN_PASSWORD_LENGTH) {
            throw new BusinessException("Le mot de passe doit contenir au moins " + MIN_PASSWORD_LENGTH + " caracteres.");
        }
        if (!password.matches(".*[A-Za-z].*") || !password.matches(".*[0-9].*")) {
            throw new BusinessException("Le mot de passe doit contenir au moins une lettre et un chiffre.");
        }
        if (confirm != null && !password.equals(confirm)) {
            throw new BusinessException("Les deux mots de passe ne correspondent pas.");
        }
    }

    static void checkUnique(UserDao dao, String username, String email, Long excludeId) {
        if (username != null && dao.usernameExists(username, excludeId)) {
            throw new BusinessException("Ce nom d'utilisateur est deja pris.");
        }
        if (email != null && dao.emailExists(email, excludeId)) {
            throw new BusinessException("Cette adresse email est deja utilisee.");
        }
    }

    static String trim(String s) {
        return s == null ? null : s.trim();
    }
}
