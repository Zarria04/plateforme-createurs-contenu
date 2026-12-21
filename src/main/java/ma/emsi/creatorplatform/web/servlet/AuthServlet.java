package ma.emsi.creatorplatform.web.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import ma.emsi.creatorplatform.exception.BusinessException;
import ma.emsi.creatorplatform.model.Role;
import ma.emsi.creatorplatform.model.User;
import ma.emsi.creatorplatform.service.AuthService;

import java.io.IOException;

/** Inscription, connexion et deconnexion. */
@WebServlet(urlPatterns = {"/login", "/register", "/logout"})
public class AuthServlet extends BaseServlet {

    private final AuthService auth = new AuthService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        switch (req.getServletPath()) {
            case "/register" -> render(req, resp, "register");
            case "/logout" -> redirect(req, resp, "/");
            default -> {
                req.setAttribute("next", safeNext(req.getParameter("next")));
                render(req, resp, "login");
            }
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        switch (req.getServletPath()) {
            case "/register" -> register(req, resp);
            case "/logout" -> {
                HttpSession s = req.getSession(false);
                if (s != null) s.invalidate();
                req.getSession(true).setAttribute("flashSuccess", "Vous etes deconnecte.");
                redirect(req, resp, "/");
            }
            default -> login(req, resp);
        }
    }

    private void login(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String next = safeNext(req.getParameter("next"));
        try {
            User user = auth.login(req.getParameter("login"), req.getParameter("password"));
            startSession(req, user);
            flash(req, "Bienvenue, " + user.getUsername() + " !");
            redirect(req, resp, next != null ? next : homeFor(user));
        } catch (BusinessException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("login", req.getParameter("login"));
            req.setAttribute("next", next);
            render(req, resp, "login");
        }
    }

    private void register(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            Role role = "CREATOR".equals(req.getParameter("role")) ? Role.CREATOR : Role.FAN;
            User user = auth.register(req.getParameter("username"), req.getParameter("email"),
                    req.getParameter("password"), req.getParameter("confirm"), role);
            startSession(req, user);
            flash(req, "Compte cree avec succes. Bienvenue !");
            redirect(req, resp, homeFor(user));
        } catch (BusinessException e) {
            req.setAttribute("error", e.getMessage());
            render(req, resp, "register");
        }
    }

    /** Nouvelle session a la connexion (protection contre la fixation de session). */
    private void startSession(HttpServletRequest req, User user) {
        HttpSession old = req.getSession(false);
        if (old != null) old.invalidate();
        HttpSession session = req.getSession(true);
        session.setAttribute(SESSION_USER, user);
    }

    static String homeFor(User user) {
        return switch (user.getRole()) {
            case ADMIN -> "/admin/dashboard";
            case CREATOR -> "/creator/dashboard";
            case FAN -> "/explore";
        };
    }

    /** N'accepte qu'un chemin interne (evite les redirections ouvertes). */
    static String safeNext(String next) {
        if (next == null || !next.startsWith("/") || next.startsWith("//") || next.contains("\\")
                || next.contains("\r") || next.contains("\n")) {
            return null;
        }
        return next;
    }
}
