package com.hit.model;

public class Evaluator extends User {
    private static final long serialVersionUID = 1L;
    private String expertise;
    private String department;

    public String getExpertise() { return expertise; }
    public void setExpertise(String expertise) { this.expertise = expertise; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
}