package com.hit.dao;

import com.hit.model.Award;
import com.hit.model.ComparisonEntry;
import com.hit.util.Dates;
import com.hit.util.Db;

import java.util.List;

public class AwardDao {

    private static final String BASE = "select a.*, t.ref_no tender_ref, t.title tender_title, "
            + "b.ref_no winning_bid_ref, s.company_name, u.full_name awarded_by_name "
            + "from awards a join tenders t on t.id=a.tender_id join bids b on b.id=a.winning_bid_id "
            + "join suppliers s on s.user_id=a.supplier_id join users u on u.id=a.awarded_by ";

    public long create(Award a) {
        return Db.insert("insert into awards(tender_id,winning_bid_id,supplier_id,award_amount,rationale,awarded_by,status) "
                        + "values(?,?,?,?,?,?,?)",
                a.getTenderId(), a.getWinningBidId(), a.getSupplierId(), a.getAwardAmount(),
                a.getRationale(), a.getAwardedBy(), a.getStatus());
    }

    public Award findByTender(long tenderId) {
        return Db.one(BASE + "where a.tender_id=?", this::map, tenderId);
    }

    public Award findForSupplier(long supplierId) {
        return Db.one(BASE + "where a.supplier_id=? order by a.awarded_at desc limit 1", this::map, supplierId);
    }

    public List<Award> listAll() {
        return Db.list(BASE + "order by a.awarded_at desc", this::map);
    }

    public void replaceComparison(long tenderId, long generatedBy, List<ComparisonEntry> entries) {
        Db.update("delete from comparison_reports where tender_id=?", tenderId);
        long reportId = Db.insert("insert into comparison_reports(tender_id,generated_by) values(?,?)", tenderId, generatedBy);
        for (ComparisonEntry e : entries) {
            Db.update("insert into comparison_entries(report_id,rank_no,bid_id,amount_visible,weighted_score,final_score) "
                            + "values(?,?,?,?,?,?)",
                    reportId, e.getRank(), e.getBidId(), e.getAmountVisible(), e.getWeightedScore(), e.getFinalScore());
        }
    }

    public List<ComparisonEntry> listComparison(long tenderId) {
        Long reportId = Db.one("select id from comparison_reports where tender_id=? order by generated_at desc limit 1",
                rs -> rs.getLong(1), tenderId);
        if (reportId == null) return java.util.Collections.emptyList();
        return Db.list("select ce.*, b.ref_no bid_ref, s.company_name, b.status from comparison_entries ce "
                + "join bids b on b.id=ce.bid_id join suppliers s on s.user_id=b.supplier_id "
                + "where ce.report_id=? order by ce.rank_no", rs -> {
            ComparisonEntry e = new ComparisonEntry();
            e.setRank(rs.getInt("rank_no"));
            e.setBidId(rs.getLong("bid_id"));
            e.setBidRef(rs.getString("bid_ref"));
            e.setCompanyName(rs.getString("company_name"));
            e.setAmountVisible(rs.getBigDecimal("amount_visible"));
            e.setWeightedScore(rs.getBigDecimal("weighted_score"));
            e.setFinalScore(rs.getBigDecimal("final_score"));
            e.setStatus(rs.getString("status"));
            return e;
        }, reportId);
    }

    private Award map(java.sql.ResultSet rs) throws java.sql.SQLException {
        Award a = new Award();
        a.setId(rs.getLong("id"));
        a.setTenderId(rs.getLong("tender_id"));
        a.setTenderRef(rs.getString("tender_ref"));
        a.setTenderTitle(rs.getString("tender_title"));
        a.setWinningBidId(rs.getLong("winning_bid_id"));
        a.setWinningBidRef(rs.getString("winning_bid_ref"));
        a.setSupplierId(rs.getLong("supplier_id"));
        a.setCompanyName(rs.getString("company_name"));
        a.setAwardAmount(rs.getBigDecimal("award_amount"));
        a.setRationale(rs.getString("rationale"));
        a.setAwardedByName(rs.getString("awarded_by_name"));
        a.setAwardedAt(Dates.fmt(rs.getTimestamp("awarded_at")));
        a.setStatus(rs.getString("status"));
        return a;
    }
}