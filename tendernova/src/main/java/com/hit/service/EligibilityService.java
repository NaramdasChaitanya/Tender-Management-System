package com.hit.service;

import com.hit.dao.BidDao;
import com.hit.dao.TenderDao;
import com.hit.model.*;
import com.hit.util.Statuses;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Implements the shared «include» use case: Validate bid eligibility. */
public class EligibilityService {
    private final TenderDao tenders = new TenderDao();
    private final BidDao bids = new BidDao();

    public List<EligibilityResult> evaluate(Bid bid, Tender tender, Supplier supplier) {
        List<EligibilityCriterion> criteria = tenders.listEligibility(tender.getId());
        List<EligibilityResult> results = new ArrayList<>();
        for (EligibilityCriterion c : criteria) {
            EligibilityResult r = new EligibilityResult();
            r.setBidId(bid.getId());
            r.setCriterionId(c.getId());
            r.setCriterionCode(c.getCode());
            r.setCriterionDescription(c.getDescription());
            check(c, bid, tender, supplier, r);
            results.add(r);
        }
        return results;
    }

    public boolean runAndSave(Bid bid, Tender tender, Supplier supplier) {
        List<EligibilityResult> results = evaluate(bid, tender, supplier);
        bids.replaceEligibility(bid.getId(), results);
        return results.stream().allMatch(EligibilityResult::isPassed);
    }

    private void check(EligibilityCriterion c, Bid bid, Tender tender, Supplier supplier, EligibilityResult r) {
        switch (c.getCode()) {
            case "EMPANELMENT": {
                boolean ok = supplier != null
                        && Statuses.Empanelment.APPROVED.equals(supplier.getEmpanelmentStatus())
                        && !supplier.isBlacklisted();
                r.setPassed(ok);
                r.setReason(ok ? "Valid empanelment on record."
                        : "Supplier is not validly empanelled or is blacklisted.");
                break;
            }
            case "CATEGORY": {
                String cats = supplier == null ? "" : String.valueOf(supplier.getCategories()).toLowerCase();
                boolean ok = cats.contains(tender.getCategory().toLowerCase());
                r.setPassed(ok);
                r.setReason(ok ? "Category matches empanelment." : "Supplier is not empanelled for " + tender.getCategory() + ".");
                break;
            }
            case "DEADLINE": {
                boolean ok = bid.getSubmittedAtTs() != null && tender.getDeadlineTs() != null
                        && !bid.getSubmittedAtTs().after(tender.getDeadlineTs());
                r.setPassed(ok);
                r.setReason(ok ? "Submitted before the closing time." : "Bid was submitted after the tender closed.");
                break;
            }
            case "AMOUNT_RANGE": {
                BigDecimal amount = bids.findByTenderAndSupplier(tender.getId(), bid.getSupplierId()) == null
                        ? bid.getSealedAmount() : bid.getSealedAmount();
                BigDecimal min = c.getMinValue() != null ? c.getMinValue() : tender.getMinBidValue();
                BigDecimal max = c.getMaxValue() != null ? c.getMaxValue() : tender.getMaxBidValue();
                boolean ok = amount != null
                        && (min == null || amount.compareTo(min) >= 0)
                        && (max == null || amount.compareTo(max) <= 0);
                r.setPassed(ok);
                r.setReason(ok ? "Amount within the advertised range."
                        : "Amount is outside the advertised range.");
                break;
            }
            case "DOCUMENTS": {
                boolean ok = !bids.listDocuments(bid.getId()).isEmpty();
                r.setPassed(ok);
                r.setReason(ok ? "Supporting documents attached." : "No supporting documents were attached.");
                break;
            }
            default:
                r.setPassed(true);
                r.setReason("Checked.");
        }
    }

    public boolean supplierCanBid(Supplier supplier, Tender tender) {
        if (supplier == null || tender == null) return false;
        if (!Statuses.Empanelment.APPROVED.equals(supplier.getEmpanelmentStatus())) return false;
        if (supplier.isBlacklisted()) return false;
        String valid = supplier.getEmpanelmentValidUntil();
        java.time.LocalDate until = com.hit.util.Dates.parseDate(valid);
        if (until != null && until.isBefore(LocalDate.now())) return false;
        String cats = String.valueOf(supplier.getCategories()).toLowerCase();
        return cats.contains(tender.getCategory().toLowerCase());
    }
}