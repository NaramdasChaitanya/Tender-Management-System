package com.hit.web;

import com.hit.model.*;
import com.hit.service.*;
import com.hit.util.Statuses;
import com.hit.util.Web;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

@WebServlet("/evaluator/*")
public class EvaluatorController extends HttpServlet {
    private final TenderService tenders = new TenderService();
    private final BidService bids = new BidService();
    private final EvaluationService evaluation = new EvaluationService();
    private final AuditService audit = new AuditService();
    private final EmpanelmentService empanelments = new EmpanelmentService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String path = req.getPathInfo() == null ? "/" : req.getPathInfo();
        User me = Web.user(req);
        switch (path) {
            case "/tender" -> board(req, res, me);
            case "/score" -> scoreForm(req, res, me);
            case "/compare" -> compare(req, res, me);
            case "/empanelment" -> {
                // "View empanelment status" for the Evaluator actor: read-only register.
                req.setAttribute("applications", empanelments.byStatus(Web.param(req, "status")));
                req.setAttribute("status", Web.param(req, "status"));
                Web.view(req, res, "evaluator/empanelment");
            }
            default -> dashboard(req, res, me);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String path = req.getPathInfo() == null ? "/" : req.getPathInfo();
        User me = Web.user(req);
        try {
            if ("/score".equals(path)) {
                long bidId = Web.longParam(req, "bidId");
                Bid bid = bids.find(bidId);
                Tender tender = tenders.find(bid.getTenderId());
                if (!Statuses.Tender.CLOSED.equals(tender.getStatus())
                        && !Statuses.Tender.UNDER_EVALUATION.equals(tender.getStatus())) {
                    throw new ValidationException("This tender is not open for evaluation.");
                }
                for (EvaluationCriterion c : tenders.find(tender.getId()).getEvaluationCriteria()) {
                    String raw = Web.param(req, "score_" + c.getId());
                    if (raw.isBlank()) continue;
                    evaluation.score(bidId, c.getId(), me.getId(), new BigDecimal(raw), Web.param(req, "comment_" + c.getId()));
                }
                evaluation.persistEvaluations(tender.getId(), me.getId());
                audit.log(me.getId(), "BID_SCORED", "bid", String.valueOf(bidId), "Scores saved", req.getRemoteAddr());
                Web.flash(req, "success", "Scores saved and ranking recalculated.");
                Web.redirect(req, res, "/evaluator/tender?id=" + tender.getId());
            } else if ("/compare".equals(path)) {
                long tenderId = Web.longParam(req, "tenderId");
                evaluation.persistEvaluations(tenderId, me.getId());
                Web.flash(req, "success", "Comparison report generated.");
                Web.redirect(req, res, "/evaluator/compare?tenderId=" + tenderId);
            } else {
                Web.redirect(req, res, "/evaluator/");
            }
        } catch (ValidationException e) {
            Web.flash(req, "error", e.getMessage());
            Web.redirect(req, res, "/evaluator/");
        }
    }

    private void dashboard(HttpServletRequest req, HttpServletResponse res, User me) throws ServletException, IOException {
        req.setAttribute("tenders", tenders.underEvaluation());
        req.setAttribute("scoredCount", evaluation.scoredCount(me.getId()));
        Web.view(req, res, "evaluator/dashboard");
    }

    private void board(HttpServletRequest req, HttpServletResponse res, User me) throws ServletException, IOException {
        Tender t = tenders.find(Web.longParam(req, "id"));
        if (t == null) { res.sendError(404); return; }
        req.setAttribute("tender", t);
        req.setAttribute("bids", evaluation.evaluationBoard(t.getId(), true));
        Web.view(req, res, "evaluator/tender");
    }

    private void scoreForm(HttpServletRequest req, HttpServletResponse res, User me) throws ServletException, IOException {
        Bid b = bids.find(Web.longParam(req, "bidId"));
        if (b == null) { res.sendError(404); return; }
        Tender t = tenders.find(b.getTenderId());
        Bid full = bids.findRevealed(b.getId());
        req.setAttribute("bid", full);
        req.setAttribute("tender", t);
        req.setAttribute("criteria", t.getEvaluationCriteria());
        Web.view(req, res, "evaluator/score");
    }

    private void compare(HttpServletRequest req, HttpServletResponse res, User me) throws ServletException, IOException {
        long tenderId = Web.longParam(req, "tenderId");
        Tender t = tenders.find(tenderId);
        if (t == null) { res.sendError(404); return; }
        req.setAttribute("tender", t);
        req.setAttribute("ranking", evaluation.ranked(tenderId));
        req.setAttribute("comparison", evaluation.comparison(tenderId));
        Web.view(req, res, "evaluator/compare");
    }
}