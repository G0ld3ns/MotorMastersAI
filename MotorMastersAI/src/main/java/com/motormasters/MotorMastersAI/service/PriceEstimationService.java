package com.motormasters.MotorMastersAI.service;

import com.motormasters.MotorMastersAI.dto.CarSearchRequest;
import com.motormasters.MotorMastersAI.dto.PriceEstimationResponse;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PriceEstimationService {

    public PriceEstimationResponse estimate(CarSearchRequest request) {
        return PriceEstimationResponse.builder()
                .estimatedPrice(0)
                .priceRangeMin(0)
                .priceRangeMax(0)
                .currency("EUR")
                .preliminary(true)
                .message("Nėra pakankamai duomenų")
                .missingFields(List.of())
                .listings(List.of())
                .build();
    }
}
