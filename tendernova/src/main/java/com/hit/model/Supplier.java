package com.hit.model;

public class Supplier extends User {
    private static final long serialVersionUID = 1L;
    private String companyName;
    private String regNo;
    private String taxId;
    private String categories;
    private String phone;
    private String address;
    private boolean blacklisted;
    private String empanelmentStatus;
    private String empanelmentValidUntil;
    private String empanelmentRemarks;

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }
    public String getRegNo() { return regNo; }
    public void setRegNo(String regNo) { this.regNo = regNo; }
    public String getTaxId() { return taxId; }
    public void setTaxId(String taxId) { this.taxId = taxId; }
    public String getCategories() { return categories; }
    public void setCategories(String categories) { this.categories = categories; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public boolean isBlacklisted() { return blacklisted; }
    public void setBlacklisted(boolean blacklisted) { this.blacklisted = blacklisted; }
    public String getEmpanelmentStatus() { return empanelmentStatus; }
    public void setEmpanelmentStatus(String empanelmentStatus) { this.empanelmentStatus = empanelmentStatus; }
    public String getEmpanelmentValidUntil() { return empanelmentValidUntil; }
    public void setEmpanelmentValidUntil(String v) { this.empanelmentValidUntil = v; }
    public String getEmpanelmentRemarks() { return empanelmentRemarks; }
    public void setEmpanelmentRemarks(String v) { this.empanelmentRemarks = v; }
}