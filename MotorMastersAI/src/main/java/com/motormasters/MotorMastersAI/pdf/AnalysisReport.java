package com.motormasters.MotorMastersAI.pdf;

import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class AnalysisReport {
    private String requestId;
    private String make;
    private String model;
    private Integer year;
    private String vin;
    private Integer mileage;
    private String fuelType;
    private String description;

    private Integer averagePrice;
    private Integer priceRangeMin;
    private Integer priceRangeMax;
    private String currency;
    private Boolean preliminary;
    private String priceMessage;

    private List<String> defects;
    private Double totalImpactEur;
    private Double totalImpactPct;
    private String recommendation;
}