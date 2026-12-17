package com.hit.dao;

import com.hit.model.Empanelment;
import com.hit.util.Dates;
import com.hit.util.Db;

import java.util.List;

public class EmpanelmentDao {

    public Empanelment findBySupplier(long supplierId) {
        return Db.one("select e.*, u.full_name, s.company_name, s.categories from empanelments e "
                + "join users u on u.id=e.supplier_id join suppliers s on s.user_id=e.supplier_id "
                + "where e.supplier_id=?", this::map, supplierId);
    }

    public List<Empanelment> listByStatus(String status) {
        String sql = "select e.*, u.full_name, s.company_name, s.categories from empanelments e "
                + "join users u on u.id=e.supplier_id join suppliers s on s.user_id=e.supplier_id ";
        if (status == null || status.isBlank()) return Db.list(sql + "order by e.applied_at desc", this::map);
        return Db.list(sql + "where e.status=? order by e.applied_at desc", this::map, status);
    }

    public long create(long supplierId, String status) {
        return Db.insert("insert into empanelments(supplier_id,status) values(?,?)", supplierId, status);
    }

    public void review(long id, String status, long reviewerId, String validUntil, String remarks) {
        Db.update("update empanelments set status=?, reviewed_by=?, reviewed_at=now(), valid_until=?, remarks=? where id=?",
                status, reviewerId, validUntil == null || validUntil.isBlank() ? null : java.sql.Date.valueOf(validUntil),
                remarks, id);
    }

    public void resetToPending(long supplierId) {
        Db.update("update empanelments set status=?, reviewed_by=null, reviewed_at=null, remarks=null where supplier_id=?",
                "PENDING", supplierId);
    }

    private Empanelment map(java.sql.ResultSet rs) throws java.sql.SQLException {
        Empanelment e = new Empanelment();
        e.setId(rs.getLong("id"));
        e.setSupplierId(rs.getLong("supplier_id"));
        e.setStatus(rs.getString("status"));
        e.setAppliedAt(Dates.fmt(rs.getTimestamp("applied_at")));
        e.setReviewedAt(Dates.fmt(rs.getTimestamp("reviewed_at")));
        e.setValidUntil(Dates.fmtDate(rs.getDate("valid_until")));
        e.setRemarks(rs.getString("remarks"));
        e.setSupplierName(rs.getString("full_name"));
        e.setCompanyName(rs.getString("company_name"));
        e.setCategories(rs.getString("categories"));
        return e;
    }
}