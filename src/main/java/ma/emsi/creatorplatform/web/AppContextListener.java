package ma.emsi.creatorplatform.web;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import ma.emsi.creatorplatform.service.SubscriptionService;
import ma.emsi.creatorplatform.util.AppConfig;
import ma.emsi.creatorplatform.util.Formatters;
import ma.emsi.creatorplatform.util.JpaUtil;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Demarrage de l'application : initialisation JPA, outils de formatage pour les JSP
 * et tache planifiee d'expiration des abonnements (toutes les heures).
 */
@WebListener
public class AppContextListener implements ServletContextListener {

    private static final Logger LOG = Logger.getLogger(AppContextListener.class.getName());
    private ScheduledExecutorService scheduler;

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        sce.getServletContext().setAttribute("fmtx", new Formatters());
        sce.getServletContext().setAttribute("commissionRate", AppConfig.commissionRate());
        try {
            JpaUtil.init();
        } catch (RuntimeException e) {
            LOG.log(Level.SEVERE, "Impossible d'initialiser la base de donnees. Verifiez DB_URL / DB_USER / DB_PASSWORD.", e);
            return;
        }
        SubscriptionService subscriptions = new SubscriptionService();
        scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "subscription-expiry");
            t.setDaemon(true);
            return t;
        });
        scheduler.scheduleAtFixedRate(() -> {
            try {
                subscriptions.expireOverdue();
            } catch (RuntimeException e) {
                LOG.log(Level.WARNING, "Echec de la tache d'expiration des abonnements", e);
            }
        }, 0, 1, TimeUnit.HOURS);
        LOG.info("Plateforme de createurs demarree.");
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        if (scheduler != null) {
            scheduler.shutdownNow();
        }
        JpaUtil.shutdown();
    }
}
