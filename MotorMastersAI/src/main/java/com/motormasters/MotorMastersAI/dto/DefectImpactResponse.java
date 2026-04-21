package com.motormasters.MotorMastersAI.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.util.List;

@Data
@AllArgsConstructor
public class DefectImpactResponse {
    private List<DefectImpactItem> defects;
    private Double totalImpactEur;
    private Double totalImpactPct;
}