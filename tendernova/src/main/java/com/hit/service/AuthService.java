package com.hit.service;

import com.hit.dao.EmpanelmentDao;
import com.hit.dao.UserDao;
import com.hit.model.Supplier;
import com.hit.model.User;
import com.hit.util.PasswordUtil;
import com.hit.util.Statuses;

public class AuthService {
    private final UserDao users = new UserDao();
    private final EmpanelmentDao empanelments = new EmpanelmentDao();

    public User login(String email, String rawPassword) {
        if (email == null || rawPassword == null) return null;
        User user = users.findByEmail(email.trim().toLowerCase());
        if (user == null) return null;
        if (!PasswordUtil.matches(rawPassword, user.getPasswordHash())) return null;
        if (!Statuses.User.ACTIVE.equals(user.getStatus())) return null;
        return user;
    }

    /** Re-reads the user so the session reflects the latest profile. */
    public User reload(long userId) { return users.findById(userId); }

    public void changePassword(long userId, String currentPassword, String newPassword, String confirm) {
        User user = users.findById(userId);
        if (user == null) throw new ValidationException("Account not found.");
        if (currentPassword == null || !PasswordUtil.matches(currentPassword, user.getPasswordHash())) {
            throw new ValidationException("Current password is incorrect.");
        }
        if (newPassword == null || newPassword.length() < 8) {
            throw new ValidationException("The new password must be at least 8 characters.");
        }
        if (!newPassword.equals(confirm)) {
            throw new ValidationException("The new password and its confirmation do not match.");
        }
        if (newPassword.equals(currentPassword)) {
            throw new ValidationException("The new password must differ from the current one.");
        }
        users.updatePasswordHash(userId, PasswordUtil.hash(newPassword));
    }

    public User updateProfile(User me, String fullName, String company, String regNo, String taxId,
                              String categories, String phone, String address) {
        if (fullName == null || fullName.isBlank()) throw new ValidationException("Name is required.");
        if (me instanceof Supplier) {
            Supplier s = (Supplier) users.findById(me.getId());
            s.setFullName(fullName.trim());
            s.setCompanyName(company == null || company.isBlank() ? fullName.trim() : company.trim());
            s.setRegNo(regNo);
            s.setTaxId(taxId);
            s.setCategories(categories == null ? "" : categories.trim());
            s.setPhone(phone);
            s.setAddress(address);
            users.updateSupplierProfile(s);
        } else {
            users.updateFullName(me.getId(), fullName.trim());
        }
        return users.findById(me.getId());
    }

    public Supplier register(String fullName, String email, String rawPassword, String company,
                             String categories, String phone, String address) {
        String normalized = email == null ? "" : email.trim().toLowerCase();
        if (fullName.isBlank() || normalized.isBlank() || rawPassword == null || rawPassword.length() < 8) {
            throw new ValidationException("Full name, email and a password of at least 8 characters are required.");
        }
        if (users.findByEmail(normalized) != null) {
            throw new ValidationException("An account with that email already exists.");
        }
        Supplier s = new Supplier();
        s.setEmail(normalized);
        s.setFullName(fullName.trim());
        s.setPasswordHash(PasswordUtil.hash(rawPassword));
        s.setRole(Statuses.Role.SUPPLIER);
        s.setStatus(Statuses.User.ACTIVE);
        s.setCompanyName(company == null || company.isBlank() ? fullName.trim() : company.trim());
        s.setCategories(categories == null ? "" : categories.trim());
        s.setPhone(phone);
        s.setAddress(address);
        long id = users.insertUser(s);
        s.setId(id);
        users.insertSupplier(s);
        empanelments.create(id, Statuses.Empanelment.PENDING);
        return s;
    }
}