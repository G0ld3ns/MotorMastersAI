package com.motormasters.MotorMastersAI.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor // Reikalinga, kad Spring galėtų lengvai kurti objektą
public class ScenarioResponse {
    private Long id;            // Pridėtas DB ID laukas
    private String requestId;
    private String scenarioType;
    private Double revenue;
    private Double purchasePrice;
    private Double repairCost;
    private Double logisticsCost;
    private Double profit;
    private Double roi;
    private Double confidence;
    private String status;
    private List<String> missingComponents;
}