package com.motormasters.MotorMastersAI.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ScenarioResponse {
    private Long id;
    private String calculationId;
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
    private LocalDateTime createdAt; 
    private List<String> missingComponents;
}