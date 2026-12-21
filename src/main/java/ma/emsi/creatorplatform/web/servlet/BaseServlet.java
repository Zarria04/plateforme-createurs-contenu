package ma.emsi.creatorplatform.web.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import ma.emsi.creatorplatform.exception.AccessDeniedException;
import ma.emsi.creatorplatform.exception.BusinessException;
import ma.emsi.creatorplatform.exception.NotFoundException;
import ma.emsi.creatorplatform.model.User;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Servlet de base : rendu des vues JSP, messages flash, lecture des parametres
 * et traduction centralisee des exceptions metier en reponses HTTP.
 */
public abstract class BaseServlet extends HttpServlet {

    public static final String SESSION_USER = "currentUser";
    private static final Logger LOG = Logger.getLogger(BaseServlet.class.getName());

    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            super.service(req, resp);
        } catch (NotFoundException e) {
            req.setAttribute("errorMessage", e.getMessage());
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, e.getMessage());
        } catch (AccessDeniedException e) {
            LOG.warning("Acces refuse (" + req.getRequestURI() + ") : " + e.getMessage());
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, e.getMessage());
        } catch (BusinessException e) {
            // Erreur metier : message affiche sur la page precedente
            flashError(req, e.getMessage());
            redirectBack(req, resp);
        } catch (RuntimeException e) {
            LOG.log(Level.SEVERE, "Erreur inattendue sur " + req.getRequestURI(), e);
            throw new ServletException("Une erreur inattendue est survenue.", e);
        }
    }

    protected void render(HttpServletRequest req, HttpServletResponse resp, String view) throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/" + view + ".jsp").forward(req, resp);
    }

    protected void redirect(HttpServletRequest req, HttpServletResponse resp, String path) throws IOException {
        resp.sendRedirect(req.getContextPath() + path);
    }

    /** Retour a la page d'origine si elle appartient a l'application, sinon a l'accueil. */
    protected void redirectBack(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String referer = req.getHeader("Referer");
        String base = req.getScheme() + "://" + req.getServerName();
        if (referer != null && referer.startsWith(base) && !referer.contains("\n") && !referer.contains("\r")) {
            resp.sendRedirect(referer);
        } else {
            redirect(req, resp, "/");
        }
    }

    protected User currentUser(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return session == null ? null : (User) session.getAttribute(SESSION_USER);
    }

    protected User requireUser(HttpServletRequest req) {
        User u = currentUser(req);
        if (u == null) {
            throw new AccessDeniedException("Vous devez etre connecte.");
        }
        return u;
    }

    protected void flash(HttpServletRequest req, String message) {
        req.getSession().setAttribute("flashSuccess", message);
    }

    protected void flashError(HttpServletRequest req, String message) {
        req.getSession().setAttribute("flashError", message);
    }

    protected String path(HttpServletRequest req) {
        String p = req.getPathInfo();
        return p == null || p.isEmpty() ? "/" : p;
    }

    protected Long longParam(HttpServletRequest req, String name) {
        String v = req.getParameter(name);
        if (v == null || v.isBlank()) return null;
        try {
            return Long.valueOf(v.trim());
        } catch (NumberFormatException e) {
            throw new BusinessException("Parametre invalide : " + name);
        }
    }

    protected Long requiredId(HttpServletRequest req) {
        Long id = longParam(req, "id");
        if (id == null) throw new NotFoundException("Identifiant manquant.");
        return id;
    }

    protected int intParam(HttpServletRequest req, String name, int defaultValue) {
        String v = req.getParameter(name);
        if (v == null || v.isBlank()) return defaultValue;
        try {
            return Integer.parseInt(v.trim());
        } catch (NumberFormatException e) {
            throw new BusinessException("Valeur numerique invalide : " + name);
        }
    }

    protected BigDecimal moneyParam(HttpServletRequest req, String name) {
        String v = req.getParameter(name);
        if (v == null || v.isBlank()) return null;
        try {
            return new BigDecimal(v.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new BusinessException("Montant invalide.");
        }
    }

    protected LocalDate dateParam(HttpServletRequest req, String name) {
        String v = req.getParameter(name);
        if (v == null || v.isBlank()) return null;
        try {
            return LocalDate.parse(v.trim());
        } catch (RuntimeException e) {
            throw new BusinessException("Date invalide : " + v);
        }
    }

    protected <E extends Enum<E>> E enumParam(HttpServletRequest req, String name, Class<E> type) {
        String v = req.getParameter(name);
        if (v == null || v.isBlank()) return null;
        try {
            return Enum.valueOf(type, v.trim());
        } catch (IllegalArgumentException e) {
            throw new BusinessException("Valeur invalide : " + name);
        }
    }
}
