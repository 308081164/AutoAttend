package org.example.atuo_attend_backend.quote.dto;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class QuoteCalculateRequest {
    private List<String> riskKeys = new ArrayList<>();
    private boolean urgencyRush;
    private Long priceConfigId;
    /** 可选：覆盖单价档位中的工期系数（预计工期 = 总人天 × 系数） */
    private BigDecimal durationCoefficientOverride;
    private Map<String, Boolean> auditChecklist = new HashMap<>();

    public List<String> getRiskKeys() { return riskKeys; }
    public void setRiskKeys(List<String> riskKeys) { this.riskKeys = riskKeys != null ? riskKeys : new ArrayList<>(); }
    public boolean isUrgencyRush() { return urgencyRush; }
    public void setUrgencyRush(boolean urgencyRush) { this.urgencyRush = urgencyRush; }
    public Long getPriceConfigId() { return priceConfigId; }
    public void setPriceConfigId(Long priceConfigId) { this.priceConfigId = priceConfigId; }
    public BigDecimal getDurationCoefficientOverride() { return durationCoefficientOverride; }
    public void setDurationCoefficientOverride(BigDecimal durationCoefficientOverride) { this.durationCoefficientOverride = durationCoefficientOverride; }
    public Map<String, Boolean> getAuditChecklist() { return auditChecklist; }
    public void setAuditChecklist(Map<String, Boolean> auditChecklist) { this.auditChecklist = auditChecklist != null ? auditChecklist : new HashMap<>(); }
}
