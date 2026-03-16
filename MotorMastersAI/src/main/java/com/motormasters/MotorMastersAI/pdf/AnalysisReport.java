package com.motormasters.MotorMastersAI.pdf;

import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class AnalysisReport {
    private String make;
    private String model;
    private int year;
    private String vin;

    private String priceEstimate;
    private String priceCondition;

    private List<String> defects;
    private String recommendation;
}