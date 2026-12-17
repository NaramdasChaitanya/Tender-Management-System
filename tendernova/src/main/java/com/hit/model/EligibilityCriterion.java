package com.hit.model;

import java.math.BigDecimal;

public class EligibilityCriterion {
    private long id;
    private long tenderId;
    private String code;
    private String description;
    private boolean mandatory;
    private BigDecimal minValue;
    private BigDecimal maxValue;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getTenderId() { return tenderId; }
    public void setTenderId(long tenderId) { this.tenderId = tenderId; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public boolean isMandatory() { return mandatory; }
    public void setMandatory(boolean mandatory) { this.mandatory = mandatory; }
    public BigDecimal getMinValue() { return minValue; }
    public void setMinValue(BigDecimal minValue) { this.minValue = minValue; }
    public BigDecimal getMaxValue() { return maxValue; }
    public void setMaxValue(BigDecimal maxValue) { this.maxValue = maxValue; }
}