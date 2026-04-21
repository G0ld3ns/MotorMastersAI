package com.motormasters.MotorMastersAI.controller;

import com.motormasters.MotorMastersAI.dto.CarSearchRequest;
import com.motormasters.MotorMastersAI.dto.PriceEstimationResponse;
import com.motormasters.MotorMastersAI.entity.AnalysisRequest;
import com.motormasters.MotorMastersAI.repository.AnalysisRequestRepository;
import com.motormasters.MotorMastersAI.service.PriceEstimationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/results")
@CrossOrigin(origins = {
        "http://localhost:5173",
        "http://localhost:5174",
        "http://localhost:5175",
        "http://localhost:5176"
})
public class ResultsController {

    private final AnalysisRequestRepository analysisRequestRepository;
    private final PriceEstimationService priceEstimationService;

    public ResultsController(
            AnalysisRequestRepository analysisRequestRepository,
            PriceEstimationService priceEstimationService
    ) {
        this.analysisRequestRepository = analysisRequestRepository;
        this.priceEstimationService = priceEstimationService;
    }

    @GetMapping("/{requestId}")
    public ResponseEntity<?> getResults(@PathVariable String requestId) {
        AnalysisRequest request = analysisRequestRepository.findById(requestId)
                .orElse(null);

        if (request == null) {
            return ResponseEntity.notFound().build();
        }

        CarSearchRequest searchRequest = new CarSearchRequest();
        searchRequest.setMake(request.getMake());
        searchRequest.setModel(request.getModel());
        searchRequest.setYear(request.getYear());
        searchRequest.setMileage(request.getMileage());
        searchRequest.setFuelType(request.getFuelType());

        PriceEstimationResponse priceData = priceEstimationService.estimate(searchRequest);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("requestId", request.getRequestId());
        response.put("make", request.getMake());
        response.put("model", request.getModel());
        response.put("year", request.getYear());
        response.put("mileage", request.getMileage());
        response.put("fuelType", request.getFuelType());
        response.put("priceData", priceData);

        return ResponseEntity.ok(response);
    }
}