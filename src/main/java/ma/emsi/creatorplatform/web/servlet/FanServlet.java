package ma.emsi.creatorplatform.web.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.emsi.creatorplatform.model.SubscriptionPlan;
import ma.emsi.creatorplatform.model.User;
import ma.emsi.creatorplatform.service.PaymentService;
import ma.emsi.creatorplatform.service.PlanService;
import ma.emsi.creatorplatform.service.SubscriptionService;
import ma.emsi.creatorplatform.service.TipService;
import ma.emsi.creatorplatform.util.AppConfig;

import java.io.IOException;

/** Espace fan : abonnements, pourboires et historique des paiements. */
@WebServlet("/fan/*")
public class FanServlet extends BaseServlet {

    private final PlanService plans = new PlanService();
    private final SubscriptionService subscriptions = new SubscriptionService();
    private final TipService tips = new TipService();
    private final PaymentService payments = new PaymentService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User fan = requireUser(req);
        switch (path(req)) {
            case "/subscribe" -> {
                SubscriptionPlan plan = plans.get(longParam(req, "planId"));
                req.setAttribute("plan", plan);
                req.setAttribute("commission", plan.getMonthlyPrice().multiply(AppConfig.commissionRate()));
                render(req, resp, "fan/checkout");
            }
            case "/payments" -> {
                req.setAttribute("payments", payments.historyOf(fan));
                render(req, resp, "fan/payments");
            }
            default -> {
                req.setAttribute("subscriptions", subscriptions.listForFan(fan));
                render(req, resp, "fan/subscriptions");
            }
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User fan = requireUser(req);
        switch (path(req)) {
            case "/subscribe" -> {
                var sub = subscriptions.subscribe(fan, longParam(req, "planId"));
                flash(req, "Paiement accepte : vous etes abonne a « " + sub.getPlan().getName() + " » jusqu'au "
                        + sub.getEndDate() + ".");
                redirect(req, resp, "/explore/creator?id=" + sub.getPlan().getCreator().getId());
            }
            case "/renew" -> {
                var sub = subscriptions.renew(fan, longParam(req, "subscriptionId"));
                flash(req, "Abonnement renouvele jusqu'au " + sub.getEndDate() + ".");
                redirect(req, resp, "/fan/subscriptions");
            }
            case "/cancel" -> {
                subscriptions.cancel(fan, longParam(req, "subscriptionId"));
                flash(req, "Abonnement annule.");
                redirect(req, resp, "/fan/subscriptions");
            }
            case "/tip" -> {
                Long creatorId = longParam(req, "creatorId");
                var tip = tips.send(fan, creatorId, moneyParam(req, "amount"), req.getParameter("message"));
                flash(req, "Merci ! Votre pourboire de " + tip.getAmount() + " MAD a ete envoye.");
                redirect(req, resp, "/explore/creator?id=" + creatorId);
            }
            default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }
}
