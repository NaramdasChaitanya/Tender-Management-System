package com.hit.dao;

import com.hit.model.*;
import com.hit.util.Dates;
import com.hit.util.Db;
import com.hit.util.Statuses;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class BidDao {

    private static final String BASE = "select b.*, t.title tender_title, t.ref_no tender_ref, "
            + "u.full_name supplier_name, s.company_name, "
            + "(select count(*) from bid_revisions r where r.bid_id=b.id) revision_count, "
            + "(select count(*) from bid_documents d where d.bid_id=b.id) document_count "
            + "from bids b join tenders t on t.id=b.tender_id "
            + "join users u on u.id=b.supplier_id join suppliers s on s.user_id=b.supplier_id ";

    public long create(Bid b) {
        return Db.insert("insert into bids(ref_no,tender_id,supplier_id,status,sealed_amount,is_sealed,"
                        + "current_revision,submission_hash) values(?,?,?,?,?,?,?,?)",
                b.getRefNo(), b.getTenderId(), b.getSupplierId(), Statuses.Bid.SUBMITTED,
                b.getSealedAmount(), 1, b.getCurrentRevision(), b.getSubmissionHash());
    }

    public void addRevision(BidRevision r, long createdBy) {
        Db.insert("insert into bid_revisions(bid_id,revision_no,amount_value,doc_hash,created_by) values(?,?,?,?,?)",
                r.getBidId(), r.getRevisionNo(), r.getAmountValue(), r.getDocHash(), createdBy);
    }

    public void updateAfterRevision(long bidId, BigDecimal amount, int revision, String hash) {
        Db.update("update bids set sealed_amount=?, current_revision=?, submission_hash=?, status=?, "
                        + "submitted_at=now(), withdrawal_reason=null, is_sealed=1 where id=?",
                amount, revision, hash, Statuses.Bid.SUBMITTED, bidId);
    }

    public void withdraw(long bidId, String reason) {
        Db.update("update bids set status=?, withdrawal_reason=?, is_sealed=1 where id=?",
                Statuses.Bid.WITHDRAWN, reason, bidId);
    }

    public Bid findById(long id, boolean reveal) {
        Bid b = Db.one(BASE + "where b.id=?", rs -> map(rs, reveal), id);
        if (b != null) hydrate(b, reveal);
        return b;
    }

    public Bid findByTenderAndSupplier(long tenderId, long supplierId) {
        Bid b = Db.one(BASE + "where b.tender_id=? and b.supplier_id=?", rs -> map(rs, true), tenderId, supplierId);
        if (b != null) hydrate(b, true);
        return b;
    }

    public List<Bid> listByTender(long tenderId, boolean reveal) {
        List<Bid> bids = Db.list(BASE + "where b.tender_id=? order by b.submitted_at", rs -> map(rs, reveal), tenderId);
        for (Bid b : bids) hydrate(b, reveal);
        return bids;
    }

    public List<Bid> listBySupplier(long supplierId) {
        List<Bid> bids = Db.list(BASE + "where b.supplier_id=? order by b.submitted_at desc", rs -> map(rs, true), supplierId);
        for (Bid b : bids) hydrate(b, true);
        return bids;
    }

    public List<Bid> activeByTender(long tenderId) {
        return Db.list(BASE + "where b.tender_id=? and b.status<>? order by b.id",
                rs -> map(rs, false), tenderId, Statuses.Bid.WITHDRAWN);
    }

    public void setStatus(long bidId, String status) {
        Db.update("update bids set status=? where id=?", status, bidId);
    }

    public void unsealForTender(long tenderId) {
        Db.update("update bids set is_sealed=0 where tender_id=?", tenderId);
    }

    public int countByTender(long tenderId) {
        return (int) Db.count("select count(*) from bids where tender_id=? and status<>?", tenderId, Statuses.Bid.WITHDRAWN);
    }

    public boolean hasActiveBid(long tenderId, long supplierId) {
        return Db.count("select count(*) from bids where tender_id=? and supplier_id=? and status<>?",
                tenderId, supplierId, Statuses.Bid.WITHDRAWN) > 0;
    }

    public void addDocument(BidDocument d) {
        Db.insert("insert into bid_documents(bid_id,doc_code,file_name,stored_name,mime_type,size_bytes) "
                        + "values(?,?,?,?,?,?)",
                d.getBidId(), d.getDocCode(), d.getFileName(), d.getStoredName(), d.getMimeType(), d.getSizeBytes());
    }

    public List<BidDocument> listDocuments(long bidId) {
        return Db.list("select * from bid_documents where bid_id=? order by uploaded_at", rs -> {
            BidDocument d = new BidDocument();
            d.setId(rs.getLong("id"));
            d.setBidId(rs.getLong("bid_id"));
            d.setDocCode(rs.getString("doc_code"));
            d.setFileName(rs.getString("file_name"));
            d.setStoredName(rs.getString("stored_name"));
            d.setMimeType(rs.getString("mime_type"));
            d.setSizeBytes(rs.getLong("size_bytes"));
            d.setUploadedAt(Dates.fmt(rs.getTimestamp("uploaded_at")));
            return d;
        }, bidId);
    }

    public BidDocument findDocument(long docId) {
        return Db.one("select * from bid_documents where id=?", rs -> {
            BidDocument d = new BidDocument();
            d.setId(rs.getLong("id"));
            d.setBidId(rs.getLong("bid_id"));
            d.setFileName(rs.getString("file_name"));
            d.setStoredName(rs.getString("stored_name"));
            d.setMimeType(rs.getString("mime_type"));
            return d;
        }, docId);
    }

    public void replaceEligibility(long bidId, List<EligibilityResult> results) {
        Db.update("delete from eligibility_results where bid_id=?", bidId);
        for (EligibilityResult r : results) {
            Db.insert("insert into eligibility_results(bid_id,criterion_id,passed,reason) values(?,?,?,?)",
                    bidId, r.getCriterionId(), r.isPassed() ? 1 : 0, r.getReason());
        }
    }

    public List<EligibilityResult> listEligibility(long bidId) {
        return Db.list("select er.*, ec.code criterion_code, ec.description criterion_description "
                + "from eligibility_results er join eligibility_criteria ec on ec.id=er.criterion_id "
                + "where er.bid_id=? order by ec.id", rs -> {
            EligibilityResult r = new EligibilityResult();
            r.setId(rs.getLong("id"));
            r.setBidId(rs.getLong("bid_id"));
            r.setCriterionId(rs.getLong("criterion_id"));
            r.setCriterionCode(rs.getString("criterion_code"));
            r.setCriterionDescription(rs.getString("criterion_description"));
            r.setPassed(rs.getBoolean("passed"));
            r.setReason(rs.getString("reason"));
            r.setCheckedAt(Dates.fmt(rs.getTimestamp("checked_at")));
            return r;
        }, bidId);
    }

    public void upsertScore(BidScore s) {
        Db.update("insert into bid_scores(bid_id,criterion_id,evaluator_id,score,comment) values(?,?,?,?,?) "
                        + "on duplicate key update score=values(score), comment=values(comment), scored_at=now()",
                s.getBidId(), s.getCriterionId(), s.getEvaluatorId(), s.getScore(), s.getComment());
    }

    public List<BidScore> listScores(long bidId) {
        return Db.list("select sc.*, ec.name criterion_name, ec.weight_pct, u.full_name evaluator_name "
                + "from bid_scores sc join evaluation_criteria ec on ec.id=sc.criterion_id "
                + "join users u on u.id=sc.evaluator_id where sc.bid_id=? order by ec.id", rs -> {
            BidScore s = new BidScore();
            s.setId(rs.getLong("id"));
            s.setBidId(rs.getLong("bid_id"));
            s.setCriterionId(rs.getLong("criterion_id"));
            s.setCriterionName(rs.getString("criterion_name"));
            s.setWeightPct(rs.getInt("weight_pct"));
            s.setEvaluatorId(rs.getLong("evaluator_id"));
            s.setEvaluatorName(rs.getString("evaluator_name"));
            s.setScore(rs.getBigDecimal("score"));
            s.setComment(rs.getString("comment"));
            s.setScoredAt(Dates.fmt(rs.getTimestamp("scored_at")));
            return s;
        }, bidId);
    }

    public void saveEvaluation(long bidId, BigDecimal weighted, boolean recommended) {
        Db.update("insert into bid_evaluations(bid_id,weighted_score,recommended,evaluated_at) values(?,?,?,now()) "
                        + "on duplicate key update weighted_score=values(weighted_score), recommended=values(recommended), evaluated_at=now()",
                bidId, weighted, recommended ? 1 : 0);
    }

    public Bid evaluationFor(long bidId) {
        return Db.one("select * from bid_evaluations where bid_id=?", rs -> {
            Bid b = new Bid();
            b.setId(rs.getLong("bid_id"));
            b.setWeightedScore(rs.getBigDecimal("weighted_score"));
            b.setRecommended(rs.getBoolean("recommended"));
            return b;
        }, bidId);
    }

    public boolean allEvaluated(long tenderId) {
        long total = Db.count("select count(*) from bids where tender_id=? and status<>?", tenderId, Statuses.Bid.WITHDRAWN);
        long done = Db.count("select count(*) from bid_evaluations e join bids b on b.id=e.bid_id "
                + "where b.tender_id=? and b.status<>?", tenderId, Statuses.Bid.WITHDRAWN);
        return total > 0 && total == done;
    }

    private void hydrate(Bid b, boolean reveal) {
        b.setRevisions(Db.list("select * from bid_revisions where bid_id=? order by revision_no", rs -> {
            BidRevision r = new BidRevision();
            r.setId(rs.getLong("id"));
            r.setBidId(rs.getLong("bid_id"));
            r.setRevisionNo(rs.getInt("revision_no"));
            r.setAmountValue(rs.getBigDecimal("amount_value"));
            r.setDocHash(rs.getString("doc_hash"));
            r.setCreatedAt(Dates.fmt(rs.getTimestamp("created_at")));
            return r;
        }, b.getId()));
        b.setDocuments(listDocuments(b.getId()));
        b.setEligibilityResults(listEligibility(b.getId()));
        b.setScores(listScores(b.getId()));
        Bid eval = evaluationFor(b.getId());
        if (eval != null) {
            b.setWeightedScore(eval.getWeightedScore());
            b.setRecommended(eval.isRecommended());
        }
        if (!b.getEligibilityResults().isEmpty()) {
            b.setEligible(b.getEligibilityResults().stream().allMatch(EligibilityResult::isPassed));
        }
    }

    private Bid map(ResultSet rs, boolean reveal) throws SQLException {
        Bid b = new Bid();
        b.setId(rs.getLong("id"));
        b.setRefNo(rs.getString("ref_no"));
        b.setTenderId(rs.getLong("tender_id"));
        b.setSupplierId(rs.getLong("supplier_id"));
        b.setSubmittedAtTs(rs.getTimestamp("submitted_at"));
        b.setSubmittedAt(Dates.fmt(rs.getTimestamp("submitted_at")));
        b.setStatus(rs.getString("status"));
        boolean sealed = rs.getBoolean("is_sealed");
        b.setSealed(sealed);
        b.setCurrentRevision(rs.getInt("current_revision"));
        b.setSubmissionHash(rs.getString("submission_hash"));
        b.setWithdrawalReason(rs.getString("withdrawal_reason"));
        b.setTenderTitle(rs.getString("tender_title"));
        b.setTenderRef(rs.getString("tender_ref"));
        b.setSupplierName(rs.getString("supplier_name"));
        b.setCompanyName(rs.getString("company_name"));
        try { b.setRevisionsCount(rs.getInt("revision_count")); } catch (SQLException ignored) { }
        try { b.setDocumentsCount(rs.getInt("document_count")); } catch (SQLException ignored) { }
        if (reveal || !sealed) b.setSealedAmount(rs.getBigDecimal("sealed_amount"));
        return b;
    }
}