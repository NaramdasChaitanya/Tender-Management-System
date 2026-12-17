package com.hit.web;

import com.hit.model.User;
import com.hit.service.AuditService;
import com.hit.service.AuthService;
import com.hit.service.ValidationException;
import com.hit.util.Statuses;
import com.hit.util.Web;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet("/auth/*")
public class AuthController extends HttpServlet {
    private final AuthService auth = new AuthService();
    private final AuditService audit = new AuditService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String path = req.getPathInfo() == null ? "/login" : req.getPathInfo();
        switch (path) {
            case "/logout" -> {
                HttpSession session = req.getSession(false);
                if (session != null) session.invalidate();
                Web.flash(req, "success", "You have been signed out.");
                Web.redirect(req, res, "/auth/login");
            }
            case "/register" -> {
                Web.csrf(req);
                Web.view(req, res, "auth/register");
            }
            default -> {
                Web.csrf(req);
                Web.view(req, res, "auth/login");
            }
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String path = req.getPathInfo() == null ? "/login" : req.getPathInfo();
        if ("/register".equals(path)) {
            register(req, res);
        } else {
            login(req, res);
        }
    }

    private void login(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String email = Web.param(req, "email");
        String password = Web.param(req, "password");
        User user = auth.login(email, password);
        if (user == null) {
            Web.csrf(req);
            req.setAttribute("error", "Invalid credentials or suspended account.");
            Web.view(req, res, "auth/login");
            return;
        }
        HttpSession session = req.getSession(true);
        req.changeSessionId();
        session.setAttribute("user", user);
        audit.log(user.getId(), "LOGIN", "user", String.valueOf(user.getId()), user.getRole(), req.getRemoteAddr());
        Web.flash(req, "success", "Welcome back, " + user.getFullName() + ".");
        String target = switch (user.getRole()) {
            case Statuses.Role.SUPPLIER -> "/supplier/";
            case Statuses.Role.EVALUATOR -> "/evaluator/";
            case Statuses.Role.ADMIN -> "/admin/";
            default -> "/scheduler/";
        };
        Web.redirect(req, res, target);
    }

    private void register(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        try {
            auth.register(Web.param(req, "fullName"), Web.param(req, "email"), Web.param(req, "password"),
                    Web.param(req, "company"), Web.param(req, "categories"), Web.param(req, "phone"),
                    Web.param(req, "address"));
            Web.flash(req, "success", "Registration received. Your empanelment is now pending review.");
            Web.redirect(req, res, "/auth/login");
        } catch (ValidationException e) {
            Web.csrf(req);
            req.setAttribute("error", e.getMessage());
            Web.view(req, res, "auth/register");
        }
    }
}