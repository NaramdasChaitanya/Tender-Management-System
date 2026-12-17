package com.hit.model;

public class EvaluationCriterion {
    private long id;
    private long tenderId;
    private String code;
    private String name;
    private int weightPct;
    private int maxScore = 100;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getTenderId() { return tenderId; }
    public void setTenderId(long tenderId) { this.tenderId = tenderId; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getWeightPct() { return weightPct; }
    public void setWeightPct(int weightPct) { this.weightPct = weightPct; }
    public int getMaxScore() { return maxScore; }
    public void setMaxScore(int maxScore) { this.maxScore = maxScore; }
}