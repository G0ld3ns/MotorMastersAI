package com.motormasters.MotorMastersAI.service;

import com.motormasters.MotorMastersAI.dto.ScenarioRequest;
import com.motormasters.MotorMastersAI.dto.ScenarioResponse;
import com.motormasters.MotorMastersAI.model.ScenarioResult;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ScenarioService {

    private final List<ScenarioResult> storage = new ArrayList<>();

    public ScenarioResponse calculate(ScenarioRequest request) {
        List<String> missing = getMissingComponents(request);

        if (!missing.isEmpty()) {
            return new ScenarioResponse(
                    request.getRequestId(),
                    request.getScenarioType(),
                    request.getRevenue(),
                    request.getPurchasePrice(),
                    request.getRepairCost(),
                    request.getLogisticsCost(),
                    null,
                    null,
                    request.getConfidence(),
                    ScenarioResult.ScenarioStatus.INCOMPLETE.name(),
                    missing
            );
        }

        double cost = calculateCost(request);

        double roi;
        if (request.getPurchasePrice() == null || request.getPurchasePrice() == 0.0) {
            roi = 100.0;
        } else {
            roi = Math.round(
                    ((request.getRevenue() - cost) / request.getPurchasePrice()) * 1000.0
            ) / 10.0;
        }

        double profit = Math.round(request.getRevenue() - cost);

        ScenarioResult result = new ScenarioResult();
        result.setRequestId(request.getRequestId());
        result.setScenarioType(
                ScenarioResult.ScenarioType.valueOf(request.getScenarioType())
        );
        result.setRevenue(request.getRevenue());
        result.setPurchasePrice(request.getPurchasePrice());
        result.setRepairCost(request.getRepairCost());
        result.setLogisticsCost(request.getLogisticsCost());
        result.setProfit(profit);
        result.setRoi(roi);
        result.setConfidence(request.getConfidence());
        result.setStatus(ScenarioResult.ScenarioStatus.COMPLETE);
        result.setMissingComponents(List.of());
        storage.add(result);

        return new ScenarioResponse(
                request.getRequestId(),
                request.getScenarioType(),
                request.getRevenue(),
                request.getPurchasePrice(),
                request.getRepairCost(),
                request.getLogisticsCost(),
                profit,
                roi,
                request.getConfidence(),
                ScenarioResult.ScenarioStatus.COMPLETE.name(),
                List.of()
        );
    }

    public List<ScenarioResponse> getScenarios(String requestId) {
        return storage.stream()
                .filter(s -> requestId.equals(s.getRequestId()))
                .map(s -> new ScenarioResponse(
                        s.getRequestId(),
                        s.getScenarioType().name(),
                        s.getRevenue(),
                        s.getPurchasePrice(),
                        s.getRepairCost(),
                        s.getLogisticsCost(),
                        s.getProfit(),
                        s.getRoi(),
                        s.getConfidence(),
                        s.getStatus().name(),
                        s.getMissingComponents()
                ))
                .collect(Collectors.toList());
    }

    private double calculateCost(ScenarioRequest request) {
        double cost = 0.0;
        if (request.getPurchasePrice() != null) cost += request.getPurchasePrice();
        if (request.getRepairCost() != null) cost += request.getRepairCost();
        if (request.getLogisticsCost() != null) cost += request.getLogisticsCost();
        return cost;
    }

    private List<String> getMissingComponents(ScenarioRequest request) {
        List<String> missing = new ArrayList<>();
        if (request.getRevenue() == null) missing.add("revenue");
        if (request.getPurchasePrice() == null) missing.add("purchasePrice");
        if (request.getRepairCost() == null &&
                !request.getScenarioType().equals("SELL_AS_IS")) {
            missing.add("repairCost");
        }
        if (request.getLogisticsCost() == null &&
                request.getScenarioType().equals("EXPORT")) {
            missing.add("logisticsCost");
        }
        return missing;
    }
}