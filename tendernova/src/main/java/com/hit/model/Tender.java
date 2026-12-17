package com.hit.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class Tender implements Serializable {
    private static final long serialVersionUID = 1L;
    private long id;
    private String refNo;
    private String title;
    private String description;
    private String category;
    private BigDecimal estimatedValue = BigDecimal.ZERO;
    private BigDecimal minBidValue;
    private BigDecimal maxBidValue;
    private String location;
    private String publishDate;
    private String deadline;
    private String openingDate;
    private String status;
    private String evaluationMethod;
    private long createdBy;
    private String createdByName;
    private String createdAt;
    private int bidCount;
    private int documentCount;
    private java.sql.Timestamp deadlineTs;
    private boolean supplierHasBid;
    private long ownBidId;
    private String ownBidStatus;
    private List<TenderDocument> documents = new ArrayList<>();
    private List<EligibilityCriterion> eligibilityCriteria = new ArrayList<>();
    private List<EvaluationCriterion> evaluationCriteria = new ArrayList<>();

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public java.sql.Timestamp getDeadlineTs() { return deadlineTs; }
    public void setDeadlineTs(java.sql.Timestamp deadlineTs) { this.deadlineTs = deadlineTs; }
    public String getRefNo() { return refNo; }
    public void setRefNo(String refNo) { this.refNo = refNo; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public BigDecimal getEstimatedValue() { return estimatedValue; }
    public void setEstimatedValue(BigDecimal estimatedValue) { this.estimatedValue = estimatedValue; }
    public BigDecimal getMinBidValue() { return minBidValue; }
    public void setMinBidValue(BigDecimal minBidValue) { this.minBidValue = minBidValue; }
    public BigDecimal getMaxBidValue() { return maxBidValue; }
    public void setMaxBidValue(BigDecimal maxBidValue) { this.maxBidValue = maxBidValue; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public String getPublishDate() { return publishDate; }
    public void setPublishDate(String publishDate) { this.publishDate = publishDate; }
    public String getDeadline() { return deadline; }
    public void setDeadline(String deadline) { this.deadline = deadline; }
    public String getOpeningDate() { return openingDate; }
    public void setOpeningDate(String openingDate) { this.openingDate = openingDate; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getEvaluationMethod() { return evaluationMethod; }
    public void setEvaluationMethod(String evaluationMethod) { this.evaluationMethod = evaluationMethod; }
    public String getCreatedByName() { return createdByName; }
    public void setCreatedByName(String createdByName) { this.createdByName = createdByName; }
    public long getCreatedBy() { return createdBy; }
    public void setCreatedBy(long createdBy) { this.createdBy = createdBy; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
    public int getBidCount() { return bidCount; }
    public void setBidCount(int bidCount) { this.bidCount = bidCount; }
    public int getDocumentCount() { return documentCount; }
    public void setDocumentCount(int documentCount) { this.documentCount = documentCount; }
    public boolean isSupplierHasBid() { return supplierHasBid; }
    public void setSupplierHasBid(boolean supplierHasBid) { this.supplierHasBid = supplierHasBid; }
    public long getOwnBidId() { return ownBidId; }
    public void setOwnBidId(long ownBidId) { this.ownBidId = ownBidId; }
    public String getOwnBidStatus() { return ownBidStatus; }
    public void setOwnBidStatus(String ownBidStatus) { this.ownBidStatus = ownBidStatus; }
    public List<TenderDocument> getDocuments() { return documents; }
    public void setDocuments(List<TenderDocument> documents) { this.documents = documents; }
    public List<EligibilityCriterion> getEligibilityCriteria() { return eligibilityCriteria; }
    public void setEligibilityCriteria(List<EligibilityCriterion> v) { this.eligibilityCriteria = v; }
    public List<EvaluationCriterion> getEvaluationCriteria() { return evaluationCriteria; }
    public void setEvaluationCriteria(List<EvaluationCriterion> v) { this.evaluationCriteria = v; }
}