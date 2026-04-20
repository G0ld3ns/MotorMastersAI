package com.motormasters.MotorMastersAI.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class AnalysisScenarioDTO {
    private String requestId;
    private String vin;
    private String make;
    private String model;
    private Integer year;
    private Integer mileage;
    private String fuelType;
    private String defects;
    private Integer averagePrice;
    private Integer purchasePrice;
    private Double repairCosts;
    private Integer income;
    private String status;
    private LocalDateTime createdAt;
}
