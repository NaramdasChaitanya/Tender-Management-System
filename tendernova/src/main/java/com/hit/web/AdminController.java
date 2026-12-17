package com.hit.web;

import com.hit.dao.UserDao;
import com.hit.model.*;
import com.hit.service.*;
import com.hit.util.Statuses;
import com.hit.util.Store;
import com.hit.util.Web;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

@WebServlet("/admin/*")
@MultipartConfig(maxFileSize = 10 * 1024 * 1024, maxRequestSize = 50 * 1024 * 1024)
public class AdminController extends HttpServlet {
    private final TenderService tenders = new TenderService();
    private final BidService bids = new BidService();
    private final EmpanelmentService empanelments = new EmpanelmentService();
    private final EvaluationService evaluation = new EvaluationService();
    private final AwardService awards = new AwardService();
    private final SchedulerService scheduler = new SchedulerService();
    private final NotificationService notifications = new NotificationService();
    private final AuditService audit = new AuditService();
    private final com.hit.dao.NoticeDao notices = new com.hit.dao.NoticeDao();
    private final UserDao users = new UserDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String path = req.getPathInfo() == null ? "/" : req.getPathInfo();
        switch (path) {
            case "/suppliers" -> {
                req.setAttribute("suppliers", users.listSuppliers());
                Web.view(req, res, "admin/suppliers");
            }
            case "/empanelment" -> {
                req.setAttribute("applications", empanelments.byStatus(Web.param(req, "status")));
                Web.view(req, res, "admin/empanelment");
            }
            case "/tenders" -> {
                req.setAttribute("tenders", tenders.all(Web.param(req, "status"), Web.param(req, "q")));
                Web.view(req, res, "admin/tenders");
            }
            case "/tenders/new" -> Web.view(req, res, "admin/tender-form");
            case "/tenders/edit" -> {
                req.setAttribute("tender", tenders.find(Web.longParam(req, "id")));
                Web.view(req, res, "admin/tender-edit");
            }
            case "/tenders/view" -> viewTender(req, res);
            case "/awards" -> {
                req.setAttribute("awards", awards.all());
                Web.view(req, res, "admin/awards");
            }
            case "/notices" -> {
                req.setAttribute("notices", notices.list());
                Web.view(req, res, "admin/notices");
            }
            case "/audit" -> {
                req.setAttribute("logs", audit.recent(100));
                Web.view(req, res, "admin/audit");
            }
            case "/jobs" -> {
                req.setAttribute("jobs", scheduler.jobs());
                Web.view(req, res, "admin/jobs");
            }
            case "/documents/download" -> download(req, res);
            default -> dashboard(req, res);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String path = req.getPathInfo() == null ? "/" : req.getPathInfo();
        Administrator me = (Administrator) Web.user(req);
        Part file = null;
        if (req.getContentType() != null && req.getContentType().toLowerCase().startsWith("multipart/")) {
            for (Part p : req.getParts()) if ("file".equals(p.getName()) && p.getSize() > 0) file = p;
        }
        if (!Web.verifyCsrf(req)) {
            res.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid CSRF token.");
            return;
        }
        try {
            switch (path) {
                case "/suppliers/status" -> {
                    users.setUserStatus(Web.longParam(req, "userId"), Web.param(req, "status"));
                    audit.log(me.getId(), "SUPPLIER_STATUS", "user", Web.param(req, "userId"), Web.param(req, "status"), req.getRemoteAddr());
                    Web.flash(req, "success", "Supplier account status updated.");
                    Web.redirect(req, res, "/admin/suppliers");
                }
                case "/suppliers/blacklist" -> {
                    boolean flag = "true".equals(Web.param(req, "blacklisted"));
                    users.setBlacklisted(Web.longParam(req, "userId"), flag);
                    audit.log(me.getId(), "SUPPLIER_BLACKLIST", "user", Web.param(req, "userId"), String.valueOf(flag), req.getRemoteAddr());
                    Web.flash(req, "success", "Blacklist flag updated.");
                    Web.redirect(req, res, "/admin/suppliers");
                }
                case "/empanelment/review" -> {
                    empanelments.review(Web.longParam(req, "id"), Web.param(req, "decision"), me.getId(),
                            Web.param(req, "validUntil"), Web.param(req, "remarks"));
                    audit.log(me.getId(), "EMPANELMENT_REVIEW", "empanelment", Web.param(req, "id"), Web.param(req, "decision"), req.getRemoteAddr());
                    Web.flash(req, "success", "Empanelment decision recorded.");
                    Web.redirect(req, res, "/admin/empanelment");
                }
                case "/tenders/new" -> {
                    Tender t = readTender(req);
                    tenders.create(t, me.getId());
                    audit.log(me.getId(), "TENDER_CREATED", "tender", String.valueOf(t.getId()), t.getRefNo(), req.getRemoteAddr());
                    Web.flash(req, "success", "Tender created as draft: " + t.getRefNo());
                    Web.redirect(req, res, "/admin/tenders");
                }
                case "/tenders/update" -> {
                    Tender t = readTender(req);
                    t.setId(Web.longParam(req, "id"));
                    tenders.update(t);
                    Web.flash(req, "success", "Tender updated.");
                    Web.redirect(req, res, "/admin/tenders/view?id=" + t.getId());
                }
                case "/tenders/publish" -> {
                    tenders.publish(Web.longParam(req, "id"));
                    audit.log(me.getId(), "TENDER_PUBLISHED", "tender", Web.param(req, "id"), "Published", req.getRemoteAddr());
                    Web.flash(req, "success", "Tender published and deadline job scheduled.");
                    Web.redirect(req, res, "/admin/tenders/view?id=" + Web.param(req, "id"));
                }
                case "/tenders/close" -> {
                    scheduler.closeTender(Web.longParam(req, "id"), me.getId(), "Closed by administrator");
                    Web.flash(req, "success", "Tender closed, bids unsealed and eligibility validated.");
                    Web.redirect(req, res, "/admin/tenders/view?id=" + Web.param(req, "id"));
                }
                case "/tenders/document" -> {
                    tenders.addDocument(Web.longParam(req, "id"), file, me.getId());
                    Web.flash(req, "success", "Document uploaded.");
                    Web.redirect(req, res, "/admin/tenders/view?id=" + Web.param(req, "id"));
                }
                case "/award" -> {
                    Award a = awards.award(Web.longParam(req, "tenderId"), Web.longParam(req, "bidId"),
                            me.getId(), Web.param(req, "rationale"));
                    audit.log(me.getId(), "TENDER_AWARDED", "award", String.valueOf(a.getId()), a.getRationale(), req.getRemoteAddr());
                    Web.flash(req, "success", "Tender awarded to " + a.getCompanyName() + ".");
                    Web.redirect(req, res, "/admin/tenders/view?id=" + a.getTenderId());
                }
                case "/notices/create" -> {
                    notices.create(Web.param(req, "title"), Web.param(req, "info"), me.getId());
                    Web.flash(req, "success", "Notice published.");
                    Web.redirect(req, res, "/admin/notices");
                }
                case "/notices/update" -> {
                    notices.update(Web.longParam(req, "id"), Web.param(req, "title"), Web.param(req, "info"));
                    Web.flash(req, "success", "Notice updated.");
                    Web.redirect(req, res, "/admin/notices");
                }
                case "/notices/delete" -> {
                    notices.delete(Web.longParam(req, "id"));
                    Web.flash(req, "success", "Notice removed.");
                    Web.redirect(req, res, "/admin/notices");
                }
                case "/jobs/run" -> {
                    int closed = scheduler.runDueJobs();
                    Web.flash(req, "success", closed + " tender(s) closed by the scheduler.");
                    Web.redirect(req, res, "/admin/jobs");
                }
                default -> Web.redirect(req, res, "/admin/");
            }
        } catch (ValidationException e) {
            Web.flash(req, "error", e.getMessage());
            Web.redirect(req, res, "/admin/");
        }
    }

    private Tender readTender(HttpServletRequest req) {
        Tender t = new Tender();
        t.setTitle(Web.param(req, "title"));
        t.setCategory(Web.param(req, "category"));
        t.setDescription(Web.param(req, "description"));
        t.setLocation(Web.param(req, "location"));
        t.setEstimatedValue(new BigDecimal(Web.param(req, "estimatedValue").isEmpty() ? "0" : Web.param(req, "estimatedValue")));
        String min = Web.param(req, "minBidValue");
        String max = Web.param(req, "maxBidValue");
        t.setMinBidValue(min.isEmpty() ? null : new BigDecimal(min));
        t.setMaxBidValue(max.isEmpty() ? null : new BigDecimal(max));
        t.setDeadline(Web.param(req, "deadline"));
        t.setEvaluationMethod("QCBS");
        return t;
    }

    private void dashboard(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        req.setAttribute("published", tenders.countByStatus(Statuses.Tender.PUBLISHED));
        req.setAttribute("draft", tenders.countByStatus(Statuses.Tender.DRAFT));
        req.setAttribute("evaluation", tenders.countByStatus(Statuses.Tender.UNDER_EVALUATION));
        req.setAttribute("awarded", tenders.countByStatus(Statuses.Tender.AWARDED));
        req.setAttribute("totalTenders", tenders.countAll());
        req.setAttribute("supplierCount", users.countByRole(Statuses.Role.SUPPLIER));
        req.setAttribute("pendingEmpanelment", empanelments.byStatus(Statuses.Empanelment.PENDING).size());
        req.setAttribute("recentTenders", tenders.all(null, null).subList(0, Math.min(5, tenders.all(null, null).size())));
        req.setAttribute("awards", awards.all());
        req.setAttribute("logs", audit.recent(8));
        Web.view(req, res, "admin/dashboard");
    }

    private void viewTender(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        long id = Web.longParam(req, "id");
        Tender t = tenders.find(id);
        if (t == null) { res.sendError(404); return; }
        req.setAttribute("tender", t);
        req.setAttribute("bids", evaluation.evaluationBoard(id, !Statuses.Tender.PUBLISHED.equals(t.getStatus())));
        req.setAttribute("comparison", evaluation.comparison(id));
        req.setAttribute("award", awards.forTender(id));
        Web.view(req, res, "admin/tender-view");
    }

    private void download(HttpServletRequest req, HttpServletResponse res) throws IOException {
        TenderDocument d = tenders.document(Web.longParam(req, "id"));
        Path path = d == null ? null : Store.resolve(d.getStoredName());
        if (path == null || !Files.exists(path)) { res.sendError(404); return; }
        res.setContentType(d.getMimeType() == null ? "application/octet-stream" : d.getMimeType());
        res.setHeader("Content-Disposition", "attachment; filename=\"" + d.getFileName().replace("\"", "") + "\"");
        Files.copy(path, res.getOutputStream());
    }
}