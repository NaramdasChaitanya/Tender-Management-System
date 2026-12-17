package com.hit.model;

public class SchedulerUser extends User {
    private static final long serialVersionUID = 1L;
    private String serviceName;

    public String getServiceName() { return serviceName; }
    public void setServiceName(String serviceName) { this.serviceName = serviceName; }
}