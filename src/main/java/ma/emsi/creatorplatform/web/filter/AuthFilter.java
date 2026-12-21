package ma.emsi.creatorplatform.web.filter;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import ma.emsi.creatorplatform.model.Role;
import ma.emsi.creatorplatform.model.User;
import ma.emsi.creatorplatform.web.servlet.BaseServlet;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Controle d'acces par role :
 * /fan/* reserve aux fans, /creator/* aux createurs, /admin/* aux administrateurs,
 * /profile et /content/* (actions) a tout utilisateur connecte.
 */
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        HttpSession session = req.getSession(false);
        User user = session == null ? null : (User) session.getAttribute(BaseServlet.SESSION_USER);
        String path = req.getRequestURI().substring(req.getContextPath().length());

        if (user == null) {
            String target = path + (req.getQueryString() == null ? "" : "?" + req.getQueryString());
            resp.sendRedirect(req.getContextPath() + "/login?next=" + URLEncoder.encode(target, StandardCharsets.UTF_8));
            return;
        }
        Role required = requiredRole(path);
        if (required != null && user.getRole() != required) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Cette page est reservee au role " + required + ".");
            return;
        }
        chain.doFilter(request, response);
    }

    static Role requiredRole(String path) {
        if (path.startsWith("/fan/")) return Role.FAN;
        if (path.startsWith("/creator/")) return Role.CREATOR;
        if (path.startsWith("/admin/")) return Role.ADMIN;
        return null;
    }
}
