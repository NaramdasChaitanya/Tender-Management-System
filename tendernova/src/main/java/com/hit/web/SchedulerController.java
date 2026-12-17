package com.hit.web;

import com.hit.service.AuditService;
import com.hit.service.SchedulerService;
import com.hit.util.Web;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/scheduler/*")
public class SchedulerController extends HttpServlet {
    private final SchedulerService scheduler = new SchedulerService();
    private final AuditService audit = new AuditService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String path = req.getPathInfo() == null ? "/" : req.getPathInfo();
        if ("/run".equals(path)) { doPost(req, res); return; }
        req.setAttribute("jobs", scheduler.jobs());
        Web.view(req, res, "scheduler/dashboard");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        if (!Web.verifyCsrf(req)) {
            res.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid CSRF token.");
            return;
        }
        int closed = scheduler.runDueJobs();
        audit.log(Web.user(req).getId(), "SCHEDULER_RUN", "job", "batch", closed + " tenders closed", req.getRemoteAddr());
        Web.flash(req, "success", closed + " due tender(s) processed.");
        Web.redirect(req, res, "/scheduler/");
    }
}