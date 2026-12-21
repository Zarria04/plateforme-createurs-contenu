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

/** Espace administrateur : tableau de bord, utilisateurs (CRUD), moderation, transactions et export CSV. */
@WebServlet("/admin/*")
public class AdminServlet extends BaseServlet {

    private final UserService users = new UserService();
    private final ContentService contents = new ContentService();
    private final PaymentService payments = new PaymentService();
    private final StatsService stats = new StatsService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        switch (path(req)) {
            case "/users" -> {
                Role role = enumParam(req, "role", Role.class);
                req.setAttribute("users", users.search(req.getParameter("q"), role));
                req.setAttribute("roles", Role.values());
                req.setAttribute("selectedRole", role);
                req.setAttribute("q", req.getParameter("q"));
                render(req, resp, "admin/users");
            }
            case "/users/new" -> userForm(req, resp, new User());
            case "/users/edit" -> userForm(req, resp, users.get(requiredId(req)));
            case "/moderation" -> {
                req.setAttribute("contents", contents.flagged());
                render(req, resp, "admin/moderation");
            }
            case "/transactions", "/transactions/export" -> transactions(req, resp);
            default -> {
                req.setAttribute("stats", stats.adminDashboard());
                render(req, resp, "admin/dashboard");
            }
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User me = requireUser(req);
        switch (path(req)) {
            case "/users/save" -> {
                Long id = longParam(req, "id");
                Role role = enumParam(req, "role", Role.class);
                boolean active = req.getParameter("active") != null;
                if (id == null) {
                    users.create(req.getParameter("username"), req.getParameter("email"), req.getParameter("password"),
                            role == null ? Role.FAN : role, req.getParameter("bio"), active);
                    flash(req, "Utilisateur cree.");
                } else {
                    User updated = users.update(me.getId(), id, req.getParameter("username"), req.getParameter("email"),
                            role == null ? Role.FAN : role, req.getParameter("bio"), active, req.getParameter("password"));
                    if (updated.getId().equals(me.getId())) {
                        req.getSession().setAttribute(SESSION_USER, updated);
                    }
                    flash(req, "Utilisateur mis a jour.");
                }
                redirect(req, resp, "/admin/users");
            }
            case "/users/delete" -> {
                users.delete(me.getId(), requiredId(req));
                flash(req, "Utilisateur supprime.");
                redirect(req, resp, "/admin/users");
            }
            case "/moderation/approve" -> {
                contents.approve(requiredId(req));
                flash(req, "Contenu valide : le signalement a ete leve.");
                redirect(req, resp, "/admin/moderation");
            }
            case "/moderation/delete" -> {
                contents.delete(me, requiredId(req));
                flash(req, "Contenu supprime.");
                redirect(req, resp, "/admin/moderation");
            }
            default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void userForm(HttpServletRequest req, HttpServletResponse resp, User u) throws ServletException, IOException {
        req.setAttribute("user", u);
        req.setAttribute("roles", Role.values());
        render(req, resp, "admin/user-form");
    }

    private void transactions(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        PaymentType type = enumParam(req, "type", PaymentType.class);
        PaymentStatus status = enumParam(req, "status", PaymentStatus.class);
        List<Payment> list = payments.search(type, status, dateParam(req, "from"), dateParam(req, "to"), req.getParameter("q"));

        if (path(req).endsWith("/export")) {
            resp.setContentType("text/csv; charset=UTF-8");
            resp.setHeader("Content-Disposition", "attachment; filename=\"transactions.csv\"");
            PrintWriter out = resp.getWriter();
            out.write('\uFEFF');
            CsvWriter.writeRow(out, List.of("ID", "Date", "Type", "Statut", "Payeur", "Beneficiaire",
                    "Montant (MAD)", "Commission (MAD)", "Part createur (MAD)"));
            for (Payment p : list) {
                CsvWriter.writeRow(out, List.of(p.getId(), String.valueOf(p.getPaidAt()), p.getType(), p.getStatus(),
                        p.getPayer() == null ? "" : p.getPayer().getUsername(), p.getBeneficiary().getUsername(),
                        p.getAmount(), p.getCommission(), p.computeCreatorShare()));
            }
            out.flush();
            return;
        }
        List<Payment> completed = list.stream().filter(p -> p.getStatus() == PaymentStatus.COMPLETED).toList();
        req.setAttribute("payments", list);
        req.setAttribute("totalAmount", completed.stream().map(Payment::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add));
        req.setAttribute("totalCommission", completed.stream().map(Payment::getCommission).reduce(BigDecimal.ZERO, BigDecimal::add));
        req.setAttribute("types", PaymentType.values());
        req.setAttribute("statuses", PaymentStatus.values());
        req.setAttribute("selectedType", type);
        req.setAttribute("selectedStatus", status);
        req.setAttribute("query", req.getQueryString() == null ? "" : req.getQueryString());
        render(req, resp, "admin/transactions");
    }
}
