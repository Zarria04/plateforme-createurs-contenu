package ma.emsi.creatorplatform.web.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.emsi.creatorplatform.model.User;
import ma.emsi.creatorplatform.service.AuthService;

import java.io.IOException;

/** Gestion du profil (email, biographie, mot de passe). */
@WebServlet("/profile")
public class ProfileServlet extends BaseServlet {

    private final AuthService auth = new AuthService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("profile", auth.reload(requireUser(req).getId()));
        render(req, resp, "profile");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = requireUser(req);
        if ("password".equals(req.getParameter("action"))) {
            auth.changePassword(user.getId(), req.getParameter("current"), req.getParameter("password"), req.getParameter("confirm"));
            flash(req, "Mot de passe modifie.");
        } else {
            User updated = auth.updateProfile(user.getId(), req.getParameter("email"), req.getParameter("bio"));
            req.getSession().setAttribute(SESSION_USER, updated);
            flash(req, "Profil mis a jour.");
        }
        redirect(req, resp, "/profile");
    }
}
