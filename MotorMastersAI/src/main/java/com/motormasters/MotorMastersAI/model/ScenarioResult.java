package com.motormasters.MotorMastersAI.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
public class ScenarioResult {
    private String requestId;
    private ScenarioType scenarioType;
    private Double revenue;
    private Double purchasePrice;
    private Double repairCost;
    private Double logisticsCost;
    private Double profit;
    private Double roi;
    private Double confidence;
    private ScenarioStatus status;
    private List<String> missingComponents;

    public enum ScenarioType {
        SELL_AS_IS,
        REPAIR_THEN_SELL,
        EXPORT
    }

    public enum ScenarioStatus {
        COMPLETE,
        INCOMPLETE
    }
}