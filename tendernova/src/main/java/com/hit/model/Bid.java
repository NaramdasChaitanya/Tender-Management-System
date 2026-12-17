package com.hit.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class Bid implements Serializable {
    private static final long serialVersionUID = 1L;
    private long id;
    private String refNo;
    private long tenderId;
    private long supplierId;
    private String submittedAt;
    private java.sql.Timestamp submittedAtTs;
    private String status;
    private BigDecimal sealedAmount;
    private boolean sealed = true;
    private int currentRevision;
    private String submissionHash;
    private String withdrawalReason;
    private String tenderTitle;
    private String tenderRef;
    private String supplierName;
    private String companyName;
    private BigDecimal weightedScore;
    private boolean recommended;
    private boolean eligible;
    private int revisionsCount;
    private int documentsCount;
    private List<BidRevision> revisions = new ArrayList<>();
    private List<BidDocument> documents = new ArrayList<>();
    private List<EligibilityResult> eligibilityResults = new ArrayList<>();
    private List<BidScore> scores = new ArrayList<>();

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getRefNo() { return refNo; }
    public void setRefNo(String refNo) { this.refNo = refNo; }
    public long getTenderId() { return tenderId; }
    public void setTenderId(long tenderId) { this.tenderId = tenderId; }
    public long getSupplierId() { return supplierId; }
    public void setSupplierId(long supplierId) { this.supplierId = supplierId; }
    public String getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(String submittedAt) { this.submittedAt = submittedAt; }
    public java.sql.Timestamp getSubmittedAtTs() { return submittedAtTs; }
    public void setSubmittedAtTs(java.sql.Timestamp submittedAtTs) { this.submittedAtTs = submittedAtTs; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public BigDecimal getSealedAmount() { return sealedAmount; }
    public void setSealedAmount(BigDecimal sealedAmount) { this.sealedAmount = sealedAmount; }
    public boolean isSealed() { return sealed; }
    public void setSealed(boolean sealed) { this.sealed = sealed; }
    public int getCurrentRevision() { return currentRevision; }
    public void setCurrentRevision(int currentRevision) { this.currentRevision = currentRevision; }
    public String getSubmissionHash() { return submissionHash; }
    public void setSubmissionHash(String submissionHash) { this.submissionHash = submissionHash; }
    public String getWithdrawalReason() { return withdrawalReason; }
    public void setWithdrawalReason(String withdrawalReason) { this.withdrawalReason = withdrawalReason; }
    public String getTenderTitle() { return tenderTitle; }
    public void setTenderTitle(String tenderTitle) { this.tenderTitle = tenderTitle; }
    public String getTenderRef() { return tenderRef; }
    public void setTenderRef(String tenderRef) { this.tenderRef = tenderRef; }
    public String getSupplierName() { return supplierName; }
    public void setSupplierName(String supplierName) { this.supplierName = supplierName; }
    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }
    public BigDecimal getWeightedScore() { return weightedScore; }
    public void setWeightedScore(BigDecimal weightedScore) { this.weightedScore = weightedScore; }
    public boolean isRecommended() { return recommended; }
    public void setRecommended(boolean recommended) { this.recommended = recommended; }
    public boolean isEligible() { return eligible; }
    public void setEligible(boolean eligible) { this.eligible = eligible; }
    public int getRevisionsCount() { return revisionsCount; }
    public void setRevisionsCount(int revisionsCount) { this.revisionsCount = revisionsCount; }
    public int getDocumentsCount() { return documentsCount; }
    public void setDocumentsCount(int documentsCount) { this.documentsCount = documentsCount; }
    public List<BidRevision> getRevisions() { return revisions; }
    public void setRevisions(List<BidRevision> revisions) { this.revisions = revisions; }
    public List<BidDocument> getDocuments() { return documents; }
    public void setDocuments(List<BidDocument> documents) { this.documents = documents; }
    public List<EligibilityResult> getEligibilityResults() { return eligibilityResults; }
    public void setEligibilityResults(List<EligibilityResult> v) { this.eligibilityResults = v; }
    public List<BidScore> getScores() { return scores; }
    public void setScores(List<BidScore> scores) { this.scores = scores; }

    public String getAmountLabel() {
        if (sealedAmount != null) return sealedAmount.toPlainString();
        return sealed ? "SEALED" : "-";
    }
}