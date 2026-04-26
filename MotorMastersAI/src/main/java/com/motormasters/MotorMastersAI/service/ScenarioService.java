package com.motormasters.MotorMastersAI.service;

import com.motormasters.MotorMastersAI.dto.ScenarioRequest;
import com.motormasters.MotorMastersAI.dto.ScenarioResponse;
import com.motormasters.MotorMastersAI.model.ScenarioResult;
import com.motormasters.MotorMastersAI.repository.ScenarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ScenarioService {

    private final ScenarioRepository scenarioRepository;

    public ScenarioResponse calculate(ScenarioRequest request) {
        List<String> missing = getMissingComponents(request);
        ScenarioResult result = new ScenarioResult();

        result.setRequestId(request.getRequestId());
        ScenarioResult.ScenarioType type = ScenarioResult.ScenarioType.valueOf(request.getScenarioType());
        result.setScenarioType(type);
        result.setRevenue(request.getRevenue());
        result.setPurchasePrice(request.getPurchasePrice());
        result.setConfidence(request.getConfidence());

        if (!missing.isEmpty()) {
            result.setStatus(ScenarioResult.ScenarioStatus.INCOMPLETE);
            result.setMissingComponents(missing);
        } else {
            double purchasePrice = request.getPurchasePrice() != null ? request.getPurchasePrice() : 0.0;
            double totalCost = purchasePrice;

            double repair = (request.getRepairCost() != null) ? request.getRepairCost() : 0.0;
            if (type != ScenarioResult.ScenarioType.SELL_AS_IS) {
                totalCost += repair;
                result.setRepairCost(repair);
            } else {
                result.setRepairCost(0.0);
            }

            double logistics = (request.getLogisticsCost() != null) ? request.getLogisticsCost() : 0.0;
            if (type == ScenarioResult.ScenarioType.EXPORT) {
                totalCost += logistics;
                result.setLogisticsCost(logistics);
            } else {
                result.setLogisticsCost(0.0);
            }

            double revenue = request.getRevenue() != null ? request.getRevenue() : 0.0;
            double profit = revenue - totalCost;
            result.setProfit(Math.round(profit * 100.0) / 100.0);

            if (totalCost > 0) {
                double rawRoi = (profit / totalCost) * 100.0;
                result.setRoi(Math.round(rawRoi * 10.0) / 10.0);
            } else {
                result.setRoi(0.0);
            }

            result.setStatus(ScenarioResult.ScenarioStatus.COMPLETE);
            result.setMissingComponents(List.of());
        }

        // Išsaugant suveiks @PrePersist ir sugeneruos calculationId bei createdAt
        ScenarioResult saved = scenarioRepository.save(result);
        return mapToResponse(saved);
    }

    public List<ScenarioResponse> getScenarios(String requestId) {
        return scenarioRepository.findByRequestId(requestId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Suranda konkretų skaičiavimą pagal sekimo kodą (Auditui).
     */
    public ScenarioResponse findByCalculationId(String calculationId) {
        return scenarioRepository.findByCalculationId(calculationId)
                .map(this::mapToResponse)
                .orElseThrow(() -> new RuntimeException("Skaičiavimas su kodu " + calculationId + " nerastas"));
    }

    public void deleteScenario(Long id) {
        scenarioRepository.deleteById(id);
    }

    private ScenarioResponse mapToResponse(ScenarioResult s) {
        return new ScenarioResponse(
                s.getId(),
                s.getCalculationId(),       // PERDUODAME calculationId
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
                s.getCreatedAt(),           // PERDUODAME datą iš DB
                s.getMissingComponents()
        );
    }

    private List<String> getMissingComponents(ScenarioRequest request) {
        List<String> missing = new ArrayList<>();
        if (request.getRevenue() == null) missing.add("revenue");
        if (request.getPurchasePrice() == null) missing.add("purchasePrice");
        if (request.getRepairCost() == null && !"SELL_AS_IS".equals(request.getScenarioType())) {
            missing.add("repairCost");
        }
        if (request.getLogisticsCost() == null && "EXPORT".equals(request.getScenarioType())) {
            missing.add("logisticsCost");
        }
        return missing;
    }
}