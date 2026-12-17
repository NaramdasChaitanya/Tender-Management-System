package com.hit.model;

import java.math.BigDecimal;

public class Award {
    private long id;
    private long tenderId;
    private String tenderRef;
    private String tenderTitle;
    private long winningBidId;
    private String winningBidRef;
    private long supplierId;
    private String companyName;
    private BigDecimal awardAmount;
    private String rationale;
    private long awardedBy;
    private String awardedByName;
    private String awardedAt;
    private String status;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getTenderId() { return tenderId; }
    public void setTenderId(long tenderId) { this.tenderId = tenderId; }
    public String getTenderRef() { return tenderRef; }
    public void setTenderRef(String tenderRef) { this.tenderRef = tenderRef; }
    public String getTenderTitle() { return tenderTitle; }
    public void setTenderTitle(String tenderTitle) { this.tenderTitle = tenderTitle; }
    public long getWinningBidId() { return winningBidId; }
    public void setWinningBidId(long winningBidId) { this.winningBidId = winningBidId; }
    public String getWinningBidRef() { return winningBidRef; }
    public void setWinningBidRef(String winningBidRef) { this.winningBidRef = winningBidRef; }
    public long getSupplierId() { return supplierId; }
    public void setSupplierId(long supplierId) { this.supplierId = supplierId; }
    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }
    public BigDecimal getAwardAmount() { return awardAmount; }
    public void setAwardAmount(BigDecimal awardAmount) { this.awardAmount = awardAmount; }
    public String getRationale() { return rationale; }
    public void setRationale(String rationale) { this.rationale = rationale; }
    public long getAwardedBy() { return awardedBy; }
    public void setAwardedBy(long awardedBy) { this.awardedBy = awardedBy; }
    public String getAwardedByName() { return awardedByName; }
    public void setAwardedByName(String awardedByName) { this.awardedByName = awardedByName; }
    public String getAwardedAt() { return awardedAt; }
    public void setAwardedAt(String awardedAt) { this.awardedAt = awardedAt; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}