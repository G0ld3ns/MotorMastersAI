package com.motormasters.MotorMastersAI.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ScenarioRequest {
    private String requestId;
    private String scenarioType;
    private Double revenue;
    private Double purchasePrice;
    private Double repairCost;
    private Double logisticsCost;
    private Double confidence;
}