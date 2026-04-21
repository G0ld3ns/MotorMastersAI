package com.motormasters.MotorMastersAI.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class DefectImpactItem {
    private String type;
    private String severity;
    private Double priceImpactEur;
    private Double priceImpactPct;
    private Boolean impactUnknown;
    private String source;
}