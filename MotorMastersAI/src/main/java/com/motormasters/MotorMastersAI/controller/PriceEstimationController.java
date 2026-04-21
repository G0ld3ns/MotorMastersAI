package com.motormasters.MotorMastersAI.controller;

import com.motormasters.MotorMastersAI.dto.CarSearchRequest;
import com.motormasters.MotorMastersAI.dto.PriceEstimationResponse;
import com.motormasters.MotorMastersAI.service.PriceEstimationService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/price-estimation")
@CrossOrigin
public class PriceEstimationController {

    private final PriceEstimationService priceEstimationService;

    public PriceEstimationController(PriceEstimationService priceEstimationService) {
        this.priceEstimationService = priceEstimationService;
    }

    @PostMapping
    public PriceEstimationResponse estimate(@RequestBody CarSearchRequest request) {
        return priceEstimationService.estimate(request);
    }
}
