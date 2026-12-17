package com.hit.model;

public class DeadlineJob {
    private long id;
    private long tenderId;
    private String tenderRef;
    private String tenderTitle;
    private String jobType;
    private String dueAt;
    private String executedAt;
    private String status;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getTenderId() { return tenderId; }
    public void setTenderId(long tenderId) { this.tenderId = tenderId; }
    public String getTenderRef() { return tenderRef; }
    public void setTenderRef(String tenderRef) { this.tenderRef = tenderRef; }
    public String getTenderTitle() { return tenderTitle; }
    public void setTenderTitle(String tenderTitle) { this.tenderTitle = tenderTitle; }
    public String getJobType() { return jobType; }
    public void setJobType(String jobType) { this.jobType = jobType; }
    public String getDueAt() { return dueAt; }
    public void setDueAt(String dueAt) { this.dueAt = dueAt; }
    public String getExecutedAt() { return executedAt; }
    public void setExecutedAt(String executedAt) { this.executedAt = executedAt; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}