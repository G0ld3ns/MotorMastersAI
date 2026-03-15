package com.motormasters.MotorMastersAI.model;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class DefectResult {
    private String requestId;
    private String type;
    private Severity severity;
    private Double priceImpactEur;
    private Double priceImpactPct;
    private Boolean impactUnknown = false;
    private Source source;

    public enum Severity { LOW, MEDIUM, HIGH }
    public enum Source { PHOTO, TEXT }
}