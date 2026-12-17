package com.hit.web;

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
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/supplier/*")
@MultipartConfig(maxFileSize = 10 * 1024 * 1024, maxRequestSize = 50 * 1024 * 1024)
public class SupplierController extends HttpServlet {
    private final TenderService tenders = new TenderService();
    private final BidService bids = new BidService();
    private final EmpanelmentService empanelments = new EmpanelmentService();
    private final AwardService awards = new AwardService();
    private final NotificationService notifications = new NotificationService();
    private final AuditService audit = new AuditService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String path = req.getPathInfo() == null ? "/" : req.getPathInfo();
        Supplier me = (Supplier) Web.user(req);
        switch (path) {
            case "/tenders" -> {
                req.setAttribute("tenders", tenders.publishedForSupplier(me.getId(), Web.param(req, "q")));
                req.setAttribute("q", Web.param(req, "q"));
                Web.view(req, res, "supplier/tenders");
            }
            case "/tender" -> showTender(req, res, me);
            case "/bid" -> bidForm(req, res, me);
            case "/bid/edit" -> editForm(req, res, me);
            case "/bids" -> {
                req.setAttribute("bids", bids.history(me.getId()));
                Web.view(req, res, "supplier/bids");
            }
            case "/awards" -> {
                req.setAttribute("award", awards.resultFor(me.getId()));
                Web.view(req, res, "supplier/awards");
            }
            case "/empanelment" -> {
                req.setAttribute("empanelment", empanelments.statusFor(me.getId()));
                Web.view(req, res, "supplier/empanelment");
            }
            case "/notifications" -> {
                req.setAttribute("notifications", notifications.forUser(me.getId(), 50));
                Web.view(req, res, "supplier/notifications");
            }
            case "/documents/download" -> downloadTenderDoc(req, res);
            case "/bid-documents/download" -> downloadBidDoc(req, res, me);
            default -> dashboard(req, res, me);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String path = req.getPathInfo() == null ? "/" : req.getPathInfo();
        Supplier me = (Supplier) Web.user(req);
        List<Part> docs = readDocs(req);
        if (!Web.verifyCsrf(req)) {
            res.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid CSRF token.");
            return;
        }
        try {
            switch (path) {
                case "/bid" -> {
                    bids.submitOrResubmit(Web.longParam(req, "tenderId"), me.getId(),
                            Web.decimalParam(req, "amount"), docs);
                    audit.log(me.getId(), "BID_SUBMITTED", "bid", String.valueOf(Web.longParam(req, "tenderId")),
                            "Sealed bid submitted", req.getRemoteAddr());
                    Web.flash(req, "success", "Sealed bid submitted. You may edit or withdraw it until the deadline.");
                    Web.redirect(req, res, "/supplier/bids");
                }
                case "/bid/edit" -> {
                    bids.edit(Web.longParam(req, "bidId"), me.getId(), Web.decimalParam(req, "amount"), docs);
                    audit.log(me.getId(), "BID_REVISED", "bid", Web.param(req, "bidId"),
                            "Bid revision submitted", req.getRemoteAddr());
                    Web.flash(req, "success", "Bid revised. A new revision has been recorded.");
                    Web.redirect(req, res, "/supplier/bids");
                }
                case "/bid/withdraw" -> {
                    bids.withdraw(Web.longParam(req, "bidId"), me.getId(), Web.param(req, "reason"));
                    audit.log(me.getId(), "BID_WITHDRAWN", "bid", Web.param(req, "bidId"),
                            Web.param(req, "reason"), req.getRemoteAddr());
                    Web.flash(req, "success", "Bid withdrawn.");
                    Web.redirect(req, res, "/supplier/bids");
                }
                case "/empanelment/apply" -> {
                    empanelments.apply(me.getId());
                    audit.log(me.getId(), "EMPANELMENT_APPLIED", "supplier", String.valueOf(me.getId()),
                            "Application submitted", req.getRemoteAddr());
                    Web.flash(req, "success", "Empanelment application submitted for review.");
                    Web.redirect(req, res, "/supplier/empanelment");
                }
                case "/notifications/read" -> {
                    notifications.markAllRead(me.getId());
                    Web.redirect(req, res, "/supplier/notifications");
                }
                default -> Web.redirect(req, res, "/supplier/");
            }
        } catch (ValidationException e) {
            Web.flash(req, "error", e.getMessage());
            String back = "/supplier/";
            if ("/bid/edit".equals(path)) back = "/supplier/bid/edit?bidId=" + Web.param(req, "bidId");
            else if ("/bid".equals(path)) back = "/supplier/bid?tenderId=" + Web.param(req, "tenderId");
            Web.redirect(req, res, back);
        }
    }

    private void dashboard(HttpServletRequest req, HttpServletResponse res, Supplier me) throws ServletException, IOException {
        req.setAttribute("empanelment", empanelments.statusFor(me.getId()));
        req.setAttribute("tenders", tenders.publishedForSupplier(me.getId(), ""));
        req.setAttribute("myBids", bids.history(me.getId()));
        req.setAttribute("award", awards.resultFor(me.getId()));
        req.setAttribute("unread", notifications.unread(me.getId()));
        Web.view(req, res, "supplier/dashboard");
    }

    private void showTender(HttpServletRequest req, HttpServletResponse res, Supplier me) throws ServletException, IOException {
        Tender t = tenders.find(Web.longParam(req, "id"));
        if (t == null) { res.sendError(404); return; }
        Bid own = bids.findByTenderAndSupplierSafe(t.getId(), me.getId());
        req.setAttribute("tender", t);
        req.setAttribute("ownBid", own);
        req.setAttribute("canBid", empanelments.isApproved(me.getId()));
        Web.view(req, res, "supplier/tender");
    }

    private void bidForm(HttpServletRequest req, HttpServletResponse res, Supplier me) throws ServletException, IOException {
        Tender t = tenders.find(Web.longParam(req, "tenderId"));
        if (t == null) { res.sendError(404); return; }
        req.setAttribute("tender", t);
        req.setAttribute("bid", bids.findByTenderAndSupplierSafe(t.getId(), me.getId()));
        Web.view(req, res, "supplier/bid-form");
    }

    private void editForm(HttpServletRequest req, HttpServletResponse res, Supplier me) throws ServletException, IOException {
        Bid b = bids.findOwn(Web.longParam(req, "bidId"), me.getId());
        if (b == null) { res.sendError(404); return; }
        req.setAttribute("bid", b);
        req.setAttribute("tender", tenders.find(b.getTenderId()));
        Web.view(req, res, "supplier/bid-edit");
    }

    private List<Part> readDocs(HttpServletRequest req) throws IOException, ServletException {
        List<Part> docs = new ArrayList<>();
        String ct = req.getContentType();
        if (ct != null && ct.toLowerCase().startsWith("multipart/")) {
            for (Part p : req.getParts()) {
                if ("documents".equals(p.getName()) && p.getSize() > 0) docs.add(p);
            }
        }
        return docs;
    }

    private void downloadTenderDoc(HttpServletRequest req, HttpServletResponse res) throws IOException {
        TenderDocument d = tenders.document(Web.longParam(req, "id"));
        send(res, d == null ? null : d.getStoredName(), d == null ? null : d.getFileName(), d == null ? null : d.getMimeType());
    }

    private void downloadBidDoc(HttpServletRequest req, HttpServletResponse res, Supplier me) throws IOException {
        BidDocument d = bids.document(Web.longParam(req, "id"));
        if (d == null) { res.sendError(404); return; }
        Bid b = bids.findOwn(d.getBidId(), me.getId());
        if (b == null) { res.sendError(403); return; }
        send(res, d.getStoredName(), d.getFileName(), d.getMimeType());
    }

    private void send(HttpServletResponse res, String stored, String fileName, String mime) throws IOException {
        Path path = Store.resolve(stored);
        if (path == null || !Files.exists(path)) { res.sendError(404); return; }
        res.setContentType(mime == null ? "application/octet-stream" : mime);
        res.setHeader("Content-Disposition", "attachment; filename=\"" + fileName.replace("\"", "") + "\"");
        Files.copy(path, res.getOutputStream());
    }
}