package ma.emsi.creatorplatform.web.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.emsi.creatorplatform.model.*;
import ma.emsi.creatorplatform.service.ContentService;
import ma.emsi.creatorplatform.service.PlanService;
import ma.emsi.creatorplatform.service.SubscriptionService;
import ma.emsi.creatorplatform.service.UserService;

import java.io.IOException;
import java.util.List;

/** Parcourir les createurs (recherche) et consulter la page d'un createur. */
@WebServlet(urlPatterns = {"/explore", "/explore/creator"})
public class ExploreServlet extends BaseServlet {

    private final UserService users = new UserService();
    private final ContentService contents = new ContentService();
    private final PlanService plans = new PlanService();
    private final SubscriptionService subscriptions = new SubscriptionService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if ("/explore/creator".equals(req.getServletPath())) {
            showCreator(req, resp);
            return;
        }
        String q = req.getParameter("q");
        req.setAttribute("q", q);
        req.setAttribute("creators", users.searchCreators(q));
        render(req, resp, "explore");
    }

    private void showCreator(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User creator = users.getActiveCreator(requiredId(req));
        User viewer = currentUser(req);
        ContentType type = enumParam(req, "type", ContentType.class);
        List<Content> list = contents.listForCreator(creator, req.getParameter("q"), type);
        List<Subscription> mySubs = viewer == null ? List.of() : subscriptions.listForFan(viewer);

        req.setAttribute("creator", creator);
        req.setAttribute("contents", list);
        req.setAttribute("accessible", list.stream().filter(c -> c.isAccessibleBy(viewer, mySubs)).map(Content::getId).toList());
        req.setAttribute("plans", plans.listForCreator(creator, true));
        req.setAttribute("activePlanIds", mySubs.stream().filter(Subscription::isActive).map(s -> s.getPlan().getId()).toList());
        req.setAttribute("types", ContentType.values());
        req.setAttribute("selectedType", type);
        req.setAttribute("q", req.getParameter("q"));
        render(req, resp, "creator-page");
    }
}
