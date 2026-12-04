package com.motormasters.MotorMastersAI.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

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

    private LocalDateTime createdAt;
    private String lastUpdated;
    private boolean stale;
}