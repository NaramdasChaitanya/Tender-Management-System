package com.hit.web;

import com.hit.model.User;
import com.hit.util.Statuses;
import com.hit.util.Web;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/** Gatekeeper for the "Authenticate request" include use case. */
@WebFilter(urlPatterns = {"/supplier/*", "/evaluator/*", "/admin/*", "/scheduler/*", "/account", "/account/*"})
public class AuthFilter implements Filter {
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;
        User user = Web.user(req);
        String path = req.getRequestURI().substring(req.getContextPath().length());

        if (user == null) {
            Web.flash(req, "error", "Please sign in to continue.");
            Web.redirect(req, res, "/auth/login");
            return;
        }
        if (path.equals("/account") || path.startsWith("/account/")) {
            chain.doFilter(request, response);   // any authenticated role
            return;
        }
        String required = path.startsWith("/supplier/") ? Statuses.Role.SUPPLIER
                : path.startsWith("/evaluator/") ? Statuses.Role.EVALUATOR
                : path.startsWith("/admin/") ? Statuses.Role.ADMIN
                : Statuses.Role.SCHEDULER;
        if (!required.equals(user.getRole())) {
            Web.flash(req, "error", "That area is not available for your role.");
            Web.redirect(req, res, "/home");
            return;
        }
        chain.doFilter(request, response);
    }
}