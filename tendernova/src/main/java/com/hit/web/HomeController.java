package com.hit.web;

import com.hit.model.User;
import com.hit.util.Statuses;
import com.hit.util.Web;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/home")
public class HomeController extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        User user = Web.user(req);
        if (user == null) {
            Web.redirect(req, res, "/auth/login");
            return;
        }
        String target = switch (user.getRole()) {
            case Statuses.Role.SUPPLIER -> "/supplier/";
            case Statuses.Role.EVALUATOR -> "/evaluator/";
            case Statuses.Role.ADMIN -> "/admin/";
            default -> "/scheduler/";
        };
        Web.redirect(req, res, target);
    }
}