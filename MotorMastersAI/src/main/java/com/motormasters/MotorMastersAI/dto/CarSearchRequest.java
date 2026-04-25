package com.motormasters.MotorMastersAI.dto;

import lombok.Data;

@Data
public class CarSearchRequest {
    private String make;
    private String model;
    private Integer year;
    private Integer mileage;
    private String fuelType;
    private Integer maxListingAgeDays;
}
