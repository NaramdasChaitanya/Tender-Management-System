package com.hit.model;

import java.math.BigDecimal;

public class ComparisonEntry {
    private int rank;
    private long bidId;
    private String bidRef;
    private String companyName;
    private BigDecimal amountVisible;
    private BigDecimal weightedScore;
    private BigDecimal finalScore;
    private String status;

    public int getRank() { return rank; }
    public void setRank(int rank) { this.rank = rank; }
    public long getBidId() { return bidId; }
    public void setBidId(long bidId) { this.bidId = bidId; }
    public String getBidRef() { return bidRef; }
    public void setBidRef(String bidRef) { this.bidRef = bidRef; }
    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }
    public BigDecimal getAmountVisible() { return amountVisible; }
    public void setAmountVisible(BigDecimal amountVisible) { this.amountVisible = amountVisible; }
    public BigDecimal getWeightedScore() { return weightedScore; }
    public void setWeightedScore(BigDecimal weightedScore) { this.weightedScore = weightedScore; }
    public BigDecimal getFinalScore() { return finalScore; }
    public void setFinalScore(BigDecimal finalScore) { this.finalScore = finalScore; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}