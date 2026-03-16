package com.motormasters.MotorMastersAI.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CarListing {
    private String title;
    private Integer price;
    private Integer year;
    private Integer mileage;
    private String fuelType;
    private String transmission;
    private String url;
    private String source;
}