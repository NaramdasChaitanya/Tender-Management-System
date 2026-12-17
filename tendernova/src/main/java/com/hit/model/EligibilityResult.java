package com.hit.model;

public class EligibilityResult {
    private long id;
    private long bidId;
    private long criterionId;
    private String criterionCode;
    private String criterionDescription;
    private boolean passed;
    private String reason;
    private String checkedAt;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getBidId() { return bidId; }
    public void setBidId(long bidId) { this.bidId = bidId; }
    public long getCriterionId() { return criterionId; }
    public void setCriterionId(long criterionId) { this.criterionId = criterionId; }
    public String getCriterionCode() { return criterionCode; }
    public void setCriterionCode(String criterionCode) { this.criterionCode = criterionCode; }
    public String getCriterionDescription() { return criterionDescription; }
    public void setCriterionDescription(String criterionDescription) { this.criterionDescription = criterionDescription; }
    public boolean isPassed() { return passed; }
    public void setPassed(boolean passed) { this.passed = passed; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public String getCheckedAt() { return checkedAt; }
    public void setCheckedAt(String checkedAt) { this.checkedAt = checkedAt; }
}