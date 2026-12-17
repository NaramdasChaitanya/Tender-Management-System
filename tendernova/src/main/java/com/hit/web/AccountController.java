package com.hit.web;

import com.hit.model.User;
import com.hit.service.AuditService;
import com.hit.service.AuthService;
import com.hit.service.ValidationException;
import com.hit.util.Web;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/** Profile and password management, available to every authenticated role. */
@WebServlet("/account/*")
public class AccountController extends HttpServlet {
    private final AuthService auth = new AuthService();
    private final AuditService audit = new AuditService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        req.setAttribute("account", auth.reload(Web.user(req).getId()));
        Web.view(req, res, "common/account");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String path = req.getPathInfo() == null ? "/" : req.getPathInfo();
        User me = Web.user(req);
        try {
            switch (path) {
                case "/profile" -> {
                    User updated = auth.updateProfile(me, Web.param(req, "fullName"), Web.param(req, "company"),
                            Web.param(req, "regNo"), Web.param(req, "taxId"), Web.param(req, "categories"),
                            Web.param(req, "phone"), Web.param(req, "address"));
                    req.getSession().setAttribute("user", updated);
                    audit.log(me.getId(), "PROFILE_UPDATED", "user", String.valueOf(me.getId()), "Profile updated", req.getRemoteAddr());
                    Web.flash(req, "success", "Profile updated.");
                }
                case "/password" -> {
                    auth.changePassword(me.getId(), req.getParameter("currentPassword"),
                            req.getParameter("newPassword"), req.getParameter("confirmPassword"));
                    audit.log(me.getId(), "PASSWORD_CHANGED", "user", String.valueOf(me.getId()), "Password changed", req.getRemoteAddr());
                    Web.flash(req, "success", "Password changed.");
                }
                default -> { }
            }
        } catch (ValidationException e) {
            Web.flash(req, "error", e.getMessage());
        }
        Web.redirect(req, res, "/account");
    }
}
