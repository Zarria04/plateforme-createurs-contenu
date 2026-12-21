package ma.emsi.creatorplatform.web.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.emsi.creatorplatform.model.User;
import ma.emsi.creatorplatform.service.ContentService;

import java.io.IOException;

/**
 * Consultation d'un contenu (/watch, public) et actions des utilisateurs connectes
 * (/content/comment, /content/comment/delete, /content/report).
 */
@WebServlet(urlPatterns = {"/watch", "/content/*"})
public class ContentServlet extends BaseServlet {

    private final ContentService contents = new ContentService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!"/watch".equals(req.getServletPath())) {
            redirect(req, resp, "/");
            return;
        }
        req.setAttribute("cp", contents.view(requiredId(req), currentUser(req)));
        render(req, resp, "content");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = requireUser(req);
        switch (path(req)) {
            case "/comment" -> {
                Long id = requiredId(req);
                contents.addComment(user, id, req.getParameter("text"));
                flash(req, "Commentaire publie.");
                redirect(req, resp, "/watch?id=" + id + "#comments");
            }
            case "/comment/delete" -> {
                Long contentId = contents.deleteComment(user, longParam(req, "commentId"));
                flash(req, "Commentaire supprime.");
                redirect(req, resp, "/watch?id=" + contentId + "#comments");
            }
            case "/report" -> {
                Long id = requiredId(req);
                contents.report(id);
                flash(req, "Merci, le contenu a ete signale a l'equipe de moderation.");
                redirect(req, resp, "/watch?id=" + id);
            }
            default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }
}
