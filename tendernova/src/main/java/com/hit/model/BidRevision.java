package com.hit.model;

import java.math.BigDecimal;

public class BidRevision {
    private long id;
    private long bidId;
    private int revisionNo;
    private BigDecimal amountValue;
    private String docHash;
    private String createdAt;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getBidId() { return bidId; }
    public void setBidId(long bidId) { this.bidId = bidId; }
    public int getRevisionNo() { return revisionNo; }
    public void setRevisionNo(int revisionNo) { this.revisionNo = revisionNo; }
    public BigDecimal getAmountValue() { return amountValue; }
    public void setAmountValue(BigDecimal amountValue) { this.amountValue = amountValue; }
    public String getDocHash() { return docHash; }
    public void setDocHash(String docHash) { this.docHash = docHash; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}