package ma.emsi.creatorplatform.util;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Persistence;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.logging.Logger;

/**
 * Gestion de l'EntityManagerFactory et des transactions.
 * <p>
 * La connexion est configurable par variables d'environnement (ou proprietes systeme) :
 * DB_URL, DB_USER, DB_PASSWORD, DB_DRIVER, DB_SCHEMA_MODE (validate | update | create).
 * Sans configuration, la base MySQL locale {@code creator_platform} est utilisee.
 */
public final class JpaUtil {

    private static final Logger LOG = Logger.getLogger(JpaUtil.class.getName());
    private static final String PERSISTENCE_UNIT = "creatorPU";
    private static volatile EntityManagerFactory emf;

    private JpaUtil() {
    }

    public static synchronized void init() {
        if (emf != null) {
            return;
        }
        Map<String, Object> props = new HashMap<>();
        override(props, "jakarta.persistence.jdbc.url", "DB_URL");
        override(props, "jakarta.persistence.jdbc.user", "DB_USER");
        override(props, "jakarta.persistence.jdbc.password", "DB_PASSWORD");
        override(props, "jakarta.persistence.jdbc.driver", "DB_DRIVER");
        override(props, "hibernate.hbm2ddl.auto", "DB_SCHEMA_MODE");
        emf = Persistence.createEntityManagerFactory(PERSISTENCE_UNIT, props);
        LOG.info("EntityManagerFactory initialisee (" + props.getOrDefault("jakarta.persistence.jdbc.url", "configuration par defaut") + ")");
    }

    private static void override(Map<String, Object> props, String key, String env) {
        String value = System.getProperty(env, System.getenv(env));
        if (value != null && !value.isBlank()) {
            props.put(key, value);
        }
    }

    public static EntityManager em() {
        if (emf == null) {
            init();
        }
        return emf.createEntityManager();
    }

    /** Execute une operation dans une transaction (commit ou rollback automatique). */
    public static <T> T inTransaction(Function<EntityManager, T> work) {
        EntityManager em = em();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            T result = work.apply(em);
            tx.commit();
            return result;
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    public static void runInTransaction(Consumer<EntityManager> work) {
        inTransaction(em -> {
            work.accept(em);
            return null;
        });
    }

    /** Execute une lecture seule (sans transaction explicite). */
    public static <T> T read(Function<EntityManager, T> work) {
        EntityManager em = em();
        try {
            return work.apply(em);
        } finally {
            em.close();
        }
    }

    public static synchronized void shutdown() {
        if (emf != null && emf.isOpen()) {
            emf.close();
            emf = null;
        }
    }
}
