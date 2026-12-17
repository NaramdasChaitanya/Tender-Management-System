package com.hit.model;

import java.math.BigDecimal;

public class BidScore {
    private long id;
    private long bidId;
    private long criterionId;
    private String criterionName;
    private int weightPct;
    private long evaluatorId;
    private String evaluatorName;
    private BigDecimal score;
    private String comment;
    private String scoredAt;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getBidId() { return bidId; }
    public void setBidId(long bidId) { this.bidId = bidId; }
    public long getCriterionId() { return criterionId; }
    public void setCriterionId(long criterionId) { this.criterionId = criterionId; }
    public String getCriterionName() { return criterionName; }
    public void setCriterionName(String criterionName) { this.criterionName = criterionName; }
    public int getWeightPct() { return weightPct; }
    public void setWeightPct(int weightPct) { this.weightPct = weightPct; }
    public long getEvaluatorId() { return evaluatorId; }
    public void setEvaluatorId(long evaluatorId) { this.evaluatorId = evaluatorId; }
    public String getEvaluatorName() { return evaluatorName; }
    public void setEvaluatorName(String evaluatorName) { this.evaluatorName = evaluatorName; }
    public BigDecimal getScore() { return score; }
    public void setScore(BigDecimal score) { this.score = score; }
    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
    public String getScoredAt() { return scoredAt; }
    public void setScoredAt(String scoredAt) { this.scoredAt = scoredAt; }
}