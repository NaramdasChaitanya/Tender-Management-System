package com.hit.service;

import com.hit.dao.AwardDao;
import com.hit.dao.BidDao;
import com.hit.dao.JobDao;
import com.hit.dao.TenderDao;
import com.hit.dao.UserDao;
import com.hit.model.*;
import com.hit.util.Statuses;

import java.util.List;

public class AwardService {
    private final AwardDao awards = new AwardDao();
    private final BidDao bids = new BidDao();
    private final TenderDao tenders = new TenderDao();
    private final UserDao users = new UserDao();
    private final JobDao jobs = new JobDao();
    private final EligibilityService eligibility = new EligibilityService();
    private final NotificationService notifications = new NotificationService();
    private final AuditService audit = new AuditService();

    public Award award(long tenderId, long bidId, long adminId, String rationale) {
        Tender tender = tenders.findById(tenderId);
        if (tender == null) throw new ValidationException("Tender not found.");
        if (!Statuses.Tender.CLOSED.equals(tender.getStatus())
                && !Statuses.Tender.UNDER_EVALUATION.equals(tender.getStatus())) {
            throw new ValidationException("Close the tender and complete evaluation before awarding.");
        }
        if (awards.findByTender(tenderId) != null) throw new ValidationException("This tender has already been awarded.");

        Bid winner = bids.findById(bidId, true);
        if (winner == null || winner.getTenderId() != tenderId) throw new ValidationException("Bid not found for this tender.");
        if (Statuses.Bid.WITHDRAWN.equals(winner.getStatus())) throw new ValidationException("A withdrawn bid cannot be awarded.");

        User u = users.findById(winner.getSupplierId());
        if (!(u instanceof Supplier)) throw new ValidationException("Supplier profile missing.");
        boolean eligible = eligibility.runAndSave(winner, tender, (Supplier) u);
        if (!eligible) throw new ValidationException("The selected bid does not pass eligibility validation.");

        Award a = new Award();
        a.setTenderId(tenderId);
        a.setWinningBidId(bidId);
        a.setSupplierId(winner.getSupplierId());
        a.setAwardAmount(winner.getSealedAmount());
        a.setRationale(rationale == null || rationale.isBlank() ? "Best evaluated offer." : rationale);
        a.setAwardedBy(adminId);
        a.setStatus(Statuses.Award.ISSUED);
        long awardId = awards.create(a);

        bids.setStatus(bidId, Statuses.Bid.ACCEPTED);
        for (Bid other : bids.activeByTender(tenderId)) {
            if (other.getId() != bidId) bids.setStatus(other.getId(), Statuses.Bid.REJECTED);
        }
        tenders.setStatus(tenderId, Statuses.Tender.AWARDED);
        jobs.cancelForTender(tenderId);

        notifications.notify(winner.getSupplierId(), "AWARD",
                "Your bid " + winner.getRefNo() + " won tender " + tender.getRefNo() + ".");
        for (Bid other : bids.activeByTender(tenderId)) {
            if (other.getId() != bidId) {
                notifications.notify(other.getSupplierId(), "AWARD",
                        "Tender " + tender.getRefNo() + " was awarded to another supplier.");
            }
        }
        audit.log(adminId, "TENDER_AWARDED", "tender", String.valueOf(tenderId),
                "Bid " + winner.getRefNo() + " awarded", null);
        a.setId(awardId);
        return a;
    }

    public Award resultFor(long supplierId) { return awards.findForSupplier(supplierId); }

    public Award forTender(long tenderId) { return awards.findByTender(tenderId); }

    public List<Award> all() { return awards.listAll(); }

    public List<ComparisonEntry> comparison(long tenderId) { return awards.listComparison(tenderId); }
}