package com.motormasters.MotorMastersAI.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class PriceEstimationResponse {
    private Integer estimatedPrice;
    private Integer priceRangeMin;
    private Integer priceRangeMax;
    private String currency;
    private boolean preliminary;
    private String message;
    private List<String> missingFields;
    private List<ComparableListingDto> listings;
}