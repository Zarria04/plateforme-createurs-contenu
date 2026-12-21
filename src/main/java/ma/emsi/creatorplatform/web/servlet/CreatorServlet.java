package ma.emsi.creatorplatform.web.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.emsi.creatorplatform.model.*;
import ma.emsi.creatorplatform.service.*;
import ma.emsi.creatorplatform.util.CsvWriter;

import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.util.List;

/** Espace createur : tableau de bord, contenus (CRUD), plans (CRUD), revenus et export CSV. */
@WebServlet("/creator/*")
public class CreatorServlet extends BaseServlet {

    private final ContentService contents = new ContentService();
    private final PlanService plans = new PlanService();
    private final PaymentService payments = new PaymentService();
    private final SubscriptionService subscriptions = new SubscriptionService();
    private final StatsService stats = new StatsService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User me = requireUser(req);
        switch (path(req)) {
            case "/contents" -> {
                ContentType type = enumParam(req, "type", ContentType.class);
                req.setAttribute("contents", contents.listForCreator(me, req.getParameter("q"), type));
                req.setAttribute("types", ContentType.values());
                req.setAttribute("selectedType", type);
                req.setAttribute("q", req.getParameter("q"));
                render(req, resp, "creator/contents");
            }
            case "/contents/new" -> contentForm(req, resp, new Content());
            case "/contents/edit" -> contentForm(req, resp, contents.getOwned(me, requiredId(req)));
            case "/plans" -> {
                req.setAttribute("plans", plans.listForCreator(me, false));
                render(req, resp, "creator/plans");
            }
            case "/plans/new" -> planForm(req, resp, new SubscriptionPlan());
            case "/plans/edit" -> planForm(req, resp, plans.getOwned(me, requiredId(req)));
            case "/earnings" -> {
                List<Payment> list = payments.earningsOf(me);
                req.setAttribute("payments", list);
                req.setAttribute("subscribers", subscriptions.listForCreator(me));
                req.setAttribute("totalNet", list.stream().map(Payment::computeCreatorShare).reduce(BigDecimal.ZERO, BigDecimal::add));
                req.setAttribute("totalCommission", list.stream().map(Payment::getCommission).reduce(BigDecimal.ZERO, BigDecimal::add));
                render(req, resp, "creator/earnings");
            }
            case "/earnings/export" -> exportEarnings(resp, payments.earningsOf(me));
            default -> {
                req.setAttribute("stats", stats.creatorDashboard(me));
                render(req, resp, "creator/dashboard");
            }
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User me = requireUser(req);
        switch (path(req)) {
            case "/contents/save" -> {
                Long id = longParam(req, "id");
                Visibility visibility = enumParam(req, "visibility", Visibility.class);
                Content c = contents.save(me, id, req.getParameter("title"), req.getParameter("description"),
                        enumParam(req, "type", ContentType.class), visibility == null ? Visibility.FREE : visibility,
                        intParam(req, "minTierLevel", 0), req.getParameter("filePath"));
                flash(req, id == null ? "Contenu publie." : "Contenu mis a jour.");
                redirect(req, resp, "/watch?id=" + c.getId());
            }
            case "/contents/delete" -> {
                contents.delete(me, requiredId(req));
                flash(req, "Contenu supprime.");
                redirect(req, resp, "/creator/contents");
            }
            case "/plans/save" -> {
                Long id = longParam(req, "id");
                plans.save(me, id, req.getParameter("name"), moneyParam(req, "monthlyPrice"),
                        intParam(req, "tierLevel", 1), req.getParameter("benefits"));
                flash(req, id == null ? "Plan cree." : "Plan mis a jour.");
                redirect(req, resp, "/creator/plans");
            }
            case "/plans/delete" -> {
                boolean deleted = plans.delete(me, requiredId(req));
                flash(req, deleted ? "Plan supprime." : "Ce plan a deja des abonnes : il a ete archive (plus de nouveaux abonnements).");
                redirect(req, resp, "/creator/plans");
            }
            default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void contentForm(HttpServletRequest req, HttpServletResponse resp, Content c) throws ServletException, IOException {
        req.setAttribute("content", c);
        req.setAttribute("types", ContentType.values());
        req.setAttribute("plans", plans.listForCreator(requireUser(req), true));
        render(req, resp, "creator/content-form");
    }

    private void planForm(HttpServletRequest req, HttpServletResponse resp, SubscriptionPlan p) throws ServletException, IOException {
        req.setAttribute("plan", p);
        render(req, resp, "creator/plan-form");
    }

    private void exportEarnings(HttpServletResponse resp, List<Payment> list) throws IOException {
        resp.setContentType("text/csv; charset=UTF-8");
        resp.setHeader("Content-Disposition", "attachment; filename=\"mes-revenus.csv\"");
        PrintWriter out = resp.getWriter();
        out.write('\uFEFF'); // BOM pour Excel
        CsvWriter.writeRow(out, List.of("Date", "Type", "Fan", "Montant (MAD)", "Commission (MAD)", "Part createur (MAD)"));
        for (Payment p : list) {
            CsvWriter.writeRow(out, List.of(String.valueOf(p.getPaidAt()), p.getType(),
                    p.getPayer() == null ? "(compte supprime)" : p.getPayer().getUsername(),
                    p.getAmount(), p.getCommission(), p.computeCreatorShare()));
        }
        out.flush();
    }
}
