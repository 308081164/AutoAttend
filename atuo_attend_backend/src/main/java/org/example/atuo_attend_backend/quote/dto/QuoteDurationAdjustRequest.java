package org.example.atuo_attend_backend.quote.dto;

import java.math.BigDecimal;

public class QuoteDurationAdjustRequest {
    private BigDecimal estimatedDurationDays;

    public BigDecimal getEstimatedDurationDays() { return estimatedDurationDays; }
    public void setEstimatedDurationDays(BigDecimal estimatedDurationDays) { this.estimatedDurationDays = estimatedDurationDays; }
}
