package com.hit.model;

public class Administrator extends User {
    private static final long serialVersionUID = 1L;
    private String designation;

    public String getDesignation() { return designation; }
    public void setDesignation(String designation) { this.designation = designation; }
}