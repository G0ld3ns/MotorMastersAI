package com.motormasters.MotorMastersAI.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ComparableListingDto {
    private String title;
    private Integer price;
    private Integer year;
    private Integer mileage;
    private String fuelType;
    private String url;
    private String source;
}
