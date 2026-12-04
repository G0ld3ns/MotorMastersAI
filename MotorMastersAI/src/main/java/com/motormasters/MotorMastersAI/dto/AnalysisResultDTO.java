package com.motormasters.MotorMastersAI.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.util.List;

@Data
@AllArgsConstructor
public class AnalysisResultDTO {
    private String requestId;
    private String vin;
    private String make;
    private String model;
    private Integer year;
    private Integer mileage;
    private String fuelType;
    private String defectsInput;
    private List<DefectImpactItem> defects;
    private Double totalImpactEur;
    private Double totalImpactPct;
}

