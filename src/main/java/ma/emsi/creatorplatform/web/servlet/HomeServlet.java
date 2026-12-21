package ma.emsi.creatorplatform.web.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.emsi.creatorplatform.service.ContentService;
import ma.emsi.creatorplatform.service.UserService;

import java.io.IOException;

/** Page d'accueil : derniers contenus et createurs a decouvrir. */
@WebServlet(urlPatterns = {"", "/home"})
public class HomeServlet extends BaseServlet {

    private final ContentService contents = new ContentService();
    private final UserService users = new UserService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("latest", contents.latest(6));
        req.setAttribute("creators", users.searchCreators(null).stream().limit(6).toList());
        render(req, resp, "home");
    }
}
