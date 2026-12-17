package com.hit.service;

import com.hit.dao.BidDao;
import com.hit.dao.TenderDao;
import com.hit.dao.UserDao;
import com.hit.model.*;
import com.hit.util.HashUtil;
import com.hit.util.Statuses;
import com.hit.util.Store;

import javax.servlet.http.Part;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.List;

public class BidService {
    private final BidDao bids = new BidDao();
    private final TenderDao tenders = new TenderDao();
    private final UserDao users = new UserDao();
    private final EligibilityService eligibility = new EligibilityService();

    public Bid submitOrResubmit(long tenderId, long supplierId, BigDecimal amount, List<Part> documents) {
        Tender tender = openTender(tenderId);
        Supplier supplier = supplier(supplierId);
        if (!eligibility.supplierCanBid(supplier, tender)) {
            throw new ValidationException("Your empanelment does not allow bidding on this tender.");
        }
        validateAmount(tender, amount);

        Bid existing = bids.findByTenderAndSupplier(tenderId, supplierId);
        if (existing != null && !Statuses.Bid.WITHDRAWN.equals(existing.getStatus())) {
            throw new ValidationException("You already have an active bid on this tender. Use Edit instead.");
        }
        int revision = existing == null ? 1 : existing.getCurrentRevision() + 1;
        long now = System.currentTimeMillis();
        String hash = HashUtil.submissionHash(tenderId, supplierId, amount, now);

        long bidId;
        if (existing == null) {
            Bid b = new Bid();
            b.setRefNo(com.hit.util.Ids.bidRef());
            b.setTenderId(tenderId);
            b.setSupplierId(supplierId);
            b.setSealedAmount(amount);
            b.setCurrentRevision(1);
            b.setSubmissionHash(hash);
            bidId = bids.create(b);
        } else {
            bids.updateAfterRevision(existing.getId(), amount, revision, hash);
            bidId = existing.getId();
        }
        saveRevision(bidId, revision, amount, hash, supplierId);
        saveDocuments(bidId, documents);
        return bids.findById(bidId, true);
    }

    public Bid edit(long bidId, long supplierId, BigDecimal amount, List<Part> documents) {
        Bid bid = bids.findById(bidId, true);
        if (bid == null || bid.getSupplierId() != supplierId) throw new ValidationException("Bid not found.");
        if (Statuses.Bid.WITHDRAWN.equals(bid.getStatus())) throw new ValidationException("A withdrawn bid cannot be edited.");
        Tender tender = openTender(bid.getTenderId());
        validateAmount(tender, amount);
        int revision = bid.getCurrentRevision() + 1;
        long now = System.currentTimeMillis();
        String hash = HashUtil.submissionHash(bid.getTenderId(), supplierId, amount, now);
        bids.updateAfterRevision(bidId, amount, revision, hash);
        saveRevision(bidId, revision, amount, hash, supplierId);
        saveDocuments(bidId, documents);
        return bids.findById(bidId, true);
    }

    public void withdraw(long bidId, long supplierId, String reason) {
        Bid bid = bids.findById(bidId, true);
        if (bid == null || bid.getSupplierId() != supplierId) throw new ValidationException("Bid not found.");
        if (!Statuses.Bid.SUBMITTED.equals(bid.getStatus())) {
            throw new ValidationException("Only a submitted bid can be withdrawn.");
        }
        openTender(bid.getTenderId());
        bids.withdraw(bidId, reason == null || reason.isBlank() ? "Supplier withdrawal" : reason);
    }

    public List<Bid> history(long supplierId) { return bids.listBySupplier(supplierId); }

    public List<Bid> forTender(long tenderId, boolean reveal) { return bids.listByTender(tenderId, reveal); }

    public Bid find(long bidId) { return bids.findById(bidId, false); }

    public Bid findRevealed(long bidId) { return bids.findById(bidId, true); }

    public Bid findByTenderAndSupplierSafe(long tenderId, long supplierId) {
        return bids.findByTenderAndSupplier(tenderId, supplierId);
    }

    public Bid findOwn(long bidId, long supplierId) {
        Bid b = bids.findById(bidId, true);
        if (b == null || b.getSupplierId() != supplierId) return null;
        return b;
    }

    public BidDocument document(long docId) { return bids.findDocument(docId); }

    public boolean hasActiveBid(long tenderId, long supplierId) { return bids.hasActiveBid(tenderId, supplierId); }

    private Tender openTender(long tenderId) {
        Tender tender = tenders.findById(tenderId);
        if (tender == null) throw new ValidationException("Tender not found.");
        if (!Statuses.Tender.PUBLISHED.equals(tender.getStatus())) {
            throw new ValidationException("This tender is not open for bidding.");
        }
        if (tender.getDeadlineTs() != null && tender.getDeadlineTs().before(new Timestamp(System.currentTimeMillis()))) {
            throw new ValidationException("The bidding window has closed.");
        }
        return tender;
    }

    private Supplier supplier(long supplierId) {
        User u = users.findById(supplierId);
        if (!(u instanceof Supplier)) throw new ValidationException("Supplier profile not found.");
        return (Supplier) u;
    }

    private void validateAmount(Tender tender, BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException("Bid amount must be greater than zero.");
        }
        if (tender.getMinBidValue() != null && amount.compareTo(tender.getMinBidValue()) < 0) {
            throw new ValidationException("Bid amount is below the minimum of " + tender.getMinBidValue() + ".");
        }
        if (tender.getMaxBidValue() != null && amount.compareTo(tender.getMaxBidValue()) > 0) {
            throw new ValidationException("Bid amount is above the maximum of " + tender.getMaxBidValue() + ".");
        }
    }

    private void saveRevision(long bidId, int revision, BigDecimal amount, String hash, long supplierId) {
        BidRevision r = new BidRevision();
        r.setBidId(bidId);
        r.setRevisionNo(revision);
        r.setAmountValue(amount);
        r.setDocHash(hash);
        bids.addRevision(r, supplierId);
    }

    private void saveDocuments(long bidId, List<Part> documents) {
        if (documents == null) return;
        for (Part part : documents) {
            if (part == null || part.getSize() == 0) continue;
            try {
                String stored = Store.save(part, "bid-" + bidId);
                BidDocument d = new BidDocument();
                d.setBidId(bidId);
                d.setDocCode("SUPPORTING");
                d.setFileName(part.getSubmittedFileName());
                d.setStoredName(stored);
                d.setMimeType(part.getContentType());
                d.setSizeBytes(part.getSize());
                bids.addDocument(d);
            } catch (IOException e) {
                throw new ValidationException("Bid document upload failed: " + e.getMessage());
            }
        }
    }
}