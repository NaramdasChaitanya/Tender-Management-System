package com.hit.dao;

import com.hit.model.*;
import com.hit.util.Dates;
import com.hit.util.Db;
import com.hit.util.Statuses;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class UserDao {

    public User findByEmail(String email) {
        User base = Db.one("select * from users where email=?", this::base, email);
        return base == null ? null : attachProfile(base);
    }

    public User findById(long id) {
        User base = Db.one("select * from users where id=?", this::base, id);
        return base == null ? null : attachProfile(base);
    }

    public List<Supplier> listSuppliers() {
        return Db.list("select u.*, s.*, e.status emp_status, e.valid_until, e.remarks, e.id emp_id "
                + "from users u join suppliers s on s.user_id=u.id "
                + "left join empanelments e on e.supplier_id=u.id order by u.full_name", this::supplier);
    }

    public List<Supplier> listSuppliersByEmpanelment(String status) {
        if (status == null) return listSuppliers();
        return Db.list("select u.*, s.*, e.status emp_status, e.valid_until, e.remarks, e.id emp_id "
                + "from users u join suppliers s on s.user_id=u.id "
                + "join empanelments e on e.supplier_id=u.id where e.status=? order by u.full_name",
                this::supplier, status);
    }

    public List<Evaluator> listEvaluators() {
        return Db.list("select u.*, ev.* from users u join evaluators ev on ev.user_id=u.id order by u.full_name",
                rs -> { Evaluator e = new Evaluator(); copyBase(base(rs), e);
                    e.setExpertise(rs.getString("expertise")); e.setDepartment(rs.getString("department")); return e; });
    }

    public long insertUser(User u) {
        return Db.insert("insert into users(email,password_hash,full_name,role,status) values(?,?,?,?,?)",
                u.getEmail(), u.getPasswordHash(), u.getFullName(), u.getRole(), u.getStatus());
    }

    public void insertSupplier(Supplier s) {
        Db.update("insert into suppliers(user_id,company_name,reg_no,tax_id,categories,phone,address,blacklisted) "
                        + "values(?,?,?,?,?,?,?,?)",
                s.getId(), s.getCompanyName(), s.getRegNo(), s.getTaxId(), s.getCategories(),
                s.getPhone(), s.getAddress(), s.isBlacklisted() ? 1 : 0);
    }

    public void insertEvaluator(Evaluator e) {
        Db.update("insert into evaluators(user_id,expertise,department) values(?,?,?)",
                e.getId(), e.getExpertise(), e.getDepartment());
    }

    public void insertAdministrator(Administrator a) {
        Db.update("insert into administrators(user_id,designation) values(?,?)", a.getId(), a.getDesignation());
    }

    public void insertScheduler(SchedulerUser s) {
        Db.update("insert into schedulers(user_id,service_name) values(?,?)", s.getId(), s.getServiceName());
    }

    public void updateSupplierProfile(Supplier s) {
        Db.update("update suppliers set company_name=?,reg_no=?,tax_id=?,categories=?,phone=?,address=? where user_id=?",
                s.getCompanyName(), s.getRegNo(), s.getTaxId(), s.getCategories(), s.getPhone(), s.getAddress(), s.getId());
        Db.update("update users set full_name=? where id=?", s.getFullName(), s.getId());
    }

    public void updateFullName(long id, String fullName) {
        Db.update("update users set full_name=? where id=?", fullName, id);
    }

    public void updatePasswordHash(long id, String passwordHash) {
        Db.update("update users set password_hash=? where id=?", passwordHash, id);
    }

    public void setUserStatus(long id, String status) {
        Db.update("update users set status=? where id=?", status, id);
    }

    public void setBlacklisted(long supplierId, boolean blacklisted) {
        Db.update("update suppliers set blacklisted=? where user_id=?", blacklisted ? 1 : 0, supplierId);
    }

    public long countByRole(String role) {
        return Db.count("select count(*) from users where role=?", role);
    }

    public Long firstIdByRole(String role) {
        return Db.one("select id from users where role=? order by id limit 1", rs -> rs.getLong(1), role);
    }

    public List<Supplier> listEligibleSuppliersForCategory(String category, long tenderId) {
        return Db.list("select u.*, s.*, e.status emp_status, e.valid_until, e.remarks "
                        + "from users u join suppliers s on s.user_id=u.id "
                        + "join empanelments e on e.supplier_id=u.id "
                        + "where e.status=? and s.blacklisted=0 and s.categories like ? "
                        + "and u.id not in (select supplier_id from bids where tender_id=? and status<>'WITHDRAWN')",
                this::supplier, Statuses.Empanelment.APPROVED, "%" + category + "%", tenderId);
    }

    private User base(ResultSet rs) throws SQLException {
        User u = new User();
        u.setId(rs.getLong("id"));
        u.setEmail(rs.getString("email"));
        u.setPasswordHash(rs.getString("password_hash"));
        u.setFullName(rs.getString("full_name"));
        u.setRole(rs.getString("role"));
        u.setStatus(rs.getString("status"));
        u.setCreatedAt(Dates.fmt(rs.getTimestamp("created_at")));
        return u;
    }

    private static void copyBase(User from, User to) {
        to.setId(from.getId());
        to.setEmail(from.getEmail());
        to.setPasswordHash(from.getPasswordHash());
        to.setFullName(from.getFullName());
        to.setRole(from.getRole());
        to.setStatus(from.getStatus());
        to.setCreatedAt(from.getCreatedAt());
    }

    private User attachProfile(User u) {
        String role = u.getRole();
        if (Statuses.Role.SUPPLIER.equals(role)) {
            Supplier s = Db.one("select u.*, s.*, e.status emp_status, e.valid_until, e.remarks "
                    + "from users u join suppliers s on s.user_id=u.id "
                    + "left join empanelments e on e.supplier_id=u.id where u.id=?", this::supplier, u.getId());
            return s == null ? u : s;
        }
        if (Statuses.Role.EVALUATOR.equals(role)) {
            Evaluator e = Db.one("select u.*, ev.* from users u join evaluators ev on ev.user_id=u.id where u.id=?",
                    rs -> { Evaluator x = new Evaluator(); copyBase(base(rs), x);
                        x.setExpertise(rs.getString("expertise")); x.setDepartment(rs.getString("department")); return x; },
                    u.getId());
            return e == null ? u : e;
        }
        if (Statuses.Role.ADMIN.equals(role)) {
            Administrator a = Db.one("select u.*, a.* from users u join administrators a on a.user_id=u.id where u.id=?",
                    rs -> { Administrator x = new Administrator(); copyBase(base(rs), x);
                        x.setDesignation(rs.getString("designation")); return x; }, u.getId());
            return a == null ? u : a;
        }
        if (Statuses.Role.SCHEDULER.equals(role)) {
            SchedulerUser s = Db.one("select u.*, sc.* from users u join schedulers sc on sc.user_id=u.id where u.id=?",
                    rs -> { SchedulerUser x = new SchedulerUser(); copyBase(base(rs), x);
                        x.setServiceName(rs.getString("service_name")); return x; }, u.getId());
            return s == null ? u : s;
        }
        return u;
    }

    private Supplier supplier(ResultSet rs) throws SQLException {
        Supplier s = new Supplier();
        copyBase(base(rs), s);
        s.setCompanyName(rs.getString("company_name"));
        s.setRegNo(rs.getString("reg_no"));
        s.setTaxId(rs.getString("tax_id"));
        s.setCategories(rs.getString("categories"));
        s.setPhone(rs.getString("phone"));
        s.setAddress(rs.getString("address"));
        s.setBlacklisted(rs.getBoolean("blacklisted"));
        try { s.setEmpanelmentStatus(rs.getString("emp_status")); } catch (SQLException ignored) { }
        try { s.setEmpanelmentValidUntil(Dates.fmtDate(rs.getDate("valid_until"))); } catch (SQLException ignored) { }
        try { s.setEmpanelmentRemarks(rs.getString("remarks")); } catch (SQLException ignored) { }
        return s;
    }
}