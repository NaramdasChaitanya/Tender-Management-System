package com.hit.dao;

import com.hit.model.*;
import com.hit.util.Dates;
import com.hit.util.Db;
import com.hit.util.Statuses;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class TenderDao {

    private static final String BASE = "select t.*, u.full_name created_by_name, "
            + "(select count(*) from bids b where b.tender_id=t.id) bid_count, "
            + "(select count(*) from tender_documents d where d.tender_id=t.id) doc_count "
            + "from tenders t join users u on u.id=t.created_by ";

    public long create(Tender t) {
        return Db.insert("insert into tenders(ref_no,title,description,category,estimated_value,min_bid_value,"
                        + "max_bid_value,location,deadline,status,evaluation_method,created_by) "
                        + "values(?,?,?,?,?,?,?,?,?,?,?,?)",
                t.getRefNo(), t.getTitle(), t.getDescription(), t.getCategory(), t.getEstimatedValue(),
                t.getMinBidValue(), t.getMaxBidValue(), t.getLocation(), Dates.ts(t.getDeadline()),
                Statuses.Tender.DRAFT, t.getEvaluationMethod(), t.getCreatedBy());
    }

    public void update(Tender t) {
        Db.update("update tenders set title=?,description=?,category=?,estimated_value=?,min_bid_value=?,"
                        + "max_bid_value=?,location=?,deadline=? where id=?",
                t.getTitle(), t.getDescription(), t.getCategory(), t.getEstimatedValue(), t.getMinBidValue(),
                t.getMaxBidValue(), t.getLocation(), Dates.ts(t.getDeadline()), t.getId());
    }

    public void publish(long id) {
        Db.update("update tenders set status=?, publish_date=now() where id=? and status=?",
                Statuses.Tender.PUBLISHED, id, Statuses.Tender.DRAFT);
    }

    public void setStatus(long id, String status) {
        Db.update("update tenders set status=? where id=?", status, id);
    }

    public void close(long id) {
        Db.update("update tenders set status=?, opening_date=now() where id=?",
                Statuses.Tender.CLOSED, id);
    }

    public Tender findById(long id) {
        Tender t = Db.one(BASE + "where t.id=?", this::map, id);
        if (t != null) hydrate(t);
        return t;
    }

    public Tender findByRef(String ref) {
        return Db.one(BASE + "where t.ref_no=?", this::map, ref);
    }

    public List<Tender> listAll(String status, String search) {
        StringBuilder sql = new StringBuilder(BASE).append("where 1=1");
        java.util.List<Object> params = new java.util.ArrayList<>();
        if (status != null && !status.isBlank()) { sql.append(" and t.status=?"); params.add(status); }
        if (search != null && !search.isBlank()) {
            sql.append(" and (t.title like ? or t.ref_no like ? or t.category like ?)");
            String like = "%" + search + "%";
            params.add(like); params.add(like); params.add(like);
        }
        sql.append(" order by t.created_at desc");
        return Db.list(sql.toString(), this::map, params.toArray());
    }

    public List<Tender> listPublishedForSupplier(long supplierId, String search) {
        StringBuilder sql = new StringBuilder(BASE)
                .append("left join bids b on b.tender_id=t.id and b.supplier_id=? ")
                .append("where t.status=? ");
        java.util.List<Object> params = new java.util.ArrayList<>();
        params.add(supplierId);
        params.add(Statuses.Tender.PUBLISHED);
        if (search != null && !search.isBlank()) {
            sql.append("and (t.title like ? or t.ref_no like ? or t.category like ?) ");
            String like = "%" + search + "%";
            params.add(like); params.add(like); params.add(like);
        }
        sql.append("order by t.deadline asc");
        // extra selected columns for the supplier's own bid
        String full = sql.toString().replace("select t.*, u.full_name created_by_name,",
                "select t.*, b.id own_bid_id, b.status own_bid_status, u.full_name created_by_name,");
        return Db.list(full, rs -> {
            Tender t = map(rs);
            long ownId = rs.getLong("own_bid_id");
            if (!rs.wasNull()) {
                t.setOwnBidId(ownId);
                t.setOwnBidStatus(rs.getString("own_bid_status"));
                t.setSupplierHasBid(!"WITHDRAWN".equals(t.getOwnBidStatus()));
            }
            return t;
        }, params.toArray());
    }

    public List<Tender> listForSupplier(long supplierId) {
        String sql = BASE.replace("select t.*, u.full_name created_by_name,",
                "select t.*, b.id own_bid_id, b.status own_bid_status, u.full_name created_by_name,")
                + "left join bids b on b.tender_id=t.id and b.supplier_id=? "
                + "where t.status in ('PUBLISHED','CLOSED','UNDER_EVALUATION','AWARDED') order by t.deadline desc";
        return Db.list(sql, rs -> {
            Tender t = map(rs);
            long ownId = rs.getLong("own_bid_id");
            if (!rs.wasNull()) {
                t.setOwnBidId(ownId);
                t.setOwnBidStatus(rs.getString("own_bid_status"));
                t.setSupplierHasBid(!"WITHDRAWN".equals(t.getOwnBidStatus()));
            }
            return t;
        }, supplierId);
    }

    public List<Tender> dueForClosing() {
        return Db.list(BASE + "where t.status=? and t.deadline<=now() order by t.deadline",
                this::map, Statuses.Tender.PUBLISHED);
    }

    public List<Tender> underEvaluation() {
        return Db.list(BASE + "where t.status in (?,?) order by t.deadline desc",
                this::map, Statuses.Tender.CLOSED, Statuses.Tender.UNDER_EVALUATION);
    }

    public long countByStatus(String status) {
        return Db.count("select count(*) from tenders where status=?", status);
    }

    public long countAll() { return Db.count("select count(*) from tenders"); }

    public void hydrate(Tender t) {
        t.setDocuments(listDocuments(t.getId()));
        t.setEligibilityCriteria(listEligibility(t.getId()));
        t.setEvaluationCriteria(listEvaluation(t.getId()));
    }

    public long addDocument(TenderDocument d) {
        return Db.insert("insert into tender_documents(tender_id,file_name,stored_name,mime_type,size_bytes,version,uploaded_by) "
                        + "values(?,?,?,?,?,?,?)",
                d.getTenderId(), d.getFileName(), d.getStoredName(), d.getMimeType(), d.getSizeBytes(),
                d.getVersion(), 1L);
    }

    public List<TenderDocument> listDocuments(long tenderId) {
        return Db.list("select * from tender_documents where tender_id=? order by uploaded_at desc", rs -> {
            TenderDocument d = new TenderDocument();
            d.setId(rs.getLong("id"));
            d.setTenderId(rs.getLong("tender_id"));
            d.setFileName(rs.getString("file_name"));
            d.setStoredName(rs.getString("stored_name"));
            d.setMimeType(rs.getString("mime_type"));
            d.setSizeBytes(rs.getLong("size_bytes"));
            d.setVersion(rs.getInt("version"));
            d.setUploadedAt(Dates.fmt(rs.getTimestamp("uploaded_at")));
            return d;
        }, tenderId);
    }

    public TenderDocument findDocument(long id) {
        return Db.one("select * from tender_documents where id=?", rs -> {
            TenderDocument d = new TenderDocument();
            d.setId(rs.getLong("id"));
            d.setTenderId(rs.getLong("tender_id"));
            d.setFileName(rs.getString("file_name"));
            d.setStoredName(rs.getString("stored_name"));
            d.setMimeType(rs.getString("mime_type"));
            d.setSizeBytes(rs.getLong("size_bytes"));
            return d;
        }, id);
    }

    public long addEligibility(EligibilityCriterion c) {
        return Db.insert("insert into eligibility_criteria(tender_id,code,description,mandatory,min_value,max_value) "
                        + "values(?,?,?,?,?,?)",
                c.getTenderId(), c.getCode(), c.getDescription(), c.isMandatory() ? 1 : 0,
                c.getMinValue(), c.getMinValue() == null ? null : c.getMaxValue());
    }

    public long addEvaluation(EvaluationCriterion c) {
        return Db.insert("insert into evaluation_criteria(tender_id,code,name,weight_pct,max_score) values(?,?,?,?,?)",
                c.getTenderId(), c.getCode(), c.getName(), c.getWeightPct(), c.getMaxScore());
    }

    public List<EligibilityCriterion> listEligibility(long tenderId) {
        return Db.list("select * from eligibility_criteria where tender_id=? order by id", rs -> {
            EligibilityCriterion c = new EligibilityCriterion();
            c.setId(rs.getLong("id"));
            c.setTenderId(rs.getLong("tender_id"));
            c.setCode(rs.getString("code"));
            c.setDescription(rs.getString("description"));
            c.setMandatory(rs.getBoolean("mandatory"));
            c.setMinValue(rs.getBigDecimal("min_value"));
            c.setMaxValue(rs.getBigDecimal("max_value"));
            return c;
        }, tenderId);
    }

    public List<EvaluationCriterion> listEvaluation(long tenderId) {
        return Db.list("select * from evaluation_criteria where tender_id=? order by id", rs -> {
            EvaluationCriterion c = new EvaluationCriterion();
            c.setId(rs.getLong("id"));
            c.setTenderId(rs.getLong("tender_id"));
            c.setCode(rs.getString("code"));
            c.setName(rs.getString("name"));
            c.setWeightPct(rs.getInt("weight_pct"));
            c.setMaxScore(rs.getInt("max_score"));
            return c;
        }, tenderId);
    }

    public List<EligibilityCriterion> eligibilityForTender(long tenderId) { return listEligibility(tenderId); }

    private Tender map(ResultSet rs) throws SQLException {
        Tender t = new Tender();
        t.setId(rs.getLong("id"));
        t.setRefNo(rs.getString("ref_no"));
        t.setTitle(rs.getString("title"));
        t.setDescription(rs.getString("description"));
        t.setCategory(rs.getString("category"));
        t.setEstimatedValue(rs.getBigDecimal("estimated_value"));
        t.setMinBidValue(rs.getBigDecimal("min_bid_value"));
        t.setMaxBidValue(rs.getBigDecimal("max_bid_value"));
        t.setLocation(rs.getString("location"));
        t.setPublishDate(Dates.fmt(rs.getTimestamp("publish_date")));
        t.setDeadlineTs(rs.getTimestamp("deadline"));
        t.setDeadline(Dates.fmt(rs.getTimestamp("deadline")));
        t.setOpeningDate(Dates.fmt(rs.getTimestamp("opening_date")));
        t.setStatus(rs.getString("status"));
        t.setEvaluationMethod(rs.getString("evaluation_method"));
        t.setCreatedByName(rs.getString("created_by_name"));
        t.setCreatedAt(Dates.fmt(rs.getTimestamp("created_at")));
        t.setBidCount(rs.getInt("bid_count"));
        t.setDocumentCount(rs.getInt("doc_count"));
        return t;
    }
}