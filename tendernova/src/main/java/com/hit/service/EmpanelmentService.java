package com.hit.service;

import com.hit.dao.EmpanelmentDao;
import com.hit.dao.UserDao;
import com.hit.model.Empanelment;
import com.hit.model.Supplier;
import com.hit.util.Statuses;

import java.time.LocalDate;
import java.util.List;

public class EmpanelmentService {
    private final EmpanelmentDao dao = new EmpanelmentDao();
    private final UserDao users = new UserDao();

    public Empanelment statusFor(long supplierId) { return dao.findBySupplier(supplierId); }

    public List<Empanelment> byStatus(String status) { return dao.listByStatus(status); }

    public List<Supplier> approvedSuppliers() { return users.listSuppliersByEmpanelment(Statuses.Empanelment.APPROVED); }

    public boolean isApproved(long supplierId) {
        Empanelment e = dao.findBySupplier(supplierId);
        if (e == null || !Statuses.Empanelment.APPROVED.equals(e.getStatus())) return false;
        String valid = e.getValidUntil();
        if (valid != null && !valid.isBlank()) {
            java.time.LocalDate until = com.hit.util.Dates.parseDate(valid);
            if (until != null && until.isBefore(LocalDate.now())) return false;
        }
        return true;
    }

    public void apply(long supplierId) { dao.resetToPending(supplierId); }

    public void review(long empanelmentId, String decision, long reviewerId, String validUntil, String remarks) {
        if (!Statuses.Empanelment.APPROVED.equals(decision)
                && !Statuses.Empanelment.REJECTED.equals(decision)
                && !Statuses.Empanelment.SUSPENDED.equals(decision)) {
            throw new ValidationException("Unknown empanelment decision: " + decision);
        }
        String valid = Statuses.Empanelment.APPROVED.equals(decision) ? validUntil : null;
        dao.review(empanelmentId, decision, reviewerId, valid, remarks);
    }
}