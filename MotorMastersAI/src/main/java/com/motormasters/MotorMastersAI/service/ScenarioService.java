package com.motormasters.MotorMastersAI.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.motormasters.MotorMastersAI.adapter.GeminiAdapter;
import com.motormasters.MotorMastersAI.dto.RecommendationResponse;
import com.motormasters.MotorMastersAI.dto.ScenarioRequest;
import com.motormasters.MotorMastersAI.dto.ScenarioResponse;
import com.motormasters.MotorMastersAI.model.ScenarioResult;
import com.motormasters.MotorMastersAI.repository.ScenarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ScenarioService {

    private final ScenarioRepository scenarioRepository;
    private final GeminiAdapter geminiAdapter; // Tavo AI adapteris
    private final ObjectMapper objectMapper;   // JSON apdorojimui

    public ScenarioResponse calculate(ScenarioRequest request) {
        List<String> missing = getMissingComponents(request);
        ScenarioResult result = new ScenarioResult();

        result.setRequestId(request.getRequestId());
        ScenarioResult.ScenarioType type = ScenarioResult.ScenarioType.valueOf(request.getScenarioType());
        result.setScenarioType(type);
        result.setRevenue(request.getRevenue());
        result.setPurchasePrice(request.getPurchasePrice());
        result.setConfidence(request.getConfidence());

        // Sugeneruojame unikalų ID skaičiavimui (atsekamumui)
        result.setCalculationId(UUID.randomUUID().toString());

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

        ScenarioResult saved = scenarioRepository.save(result);
        return mapToResponse(saved);
    }

    public List<ScenarioResponse> getScenarios(String requestId) {
        return scenarioRepository.findByRequestId(requestId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public RecommendationResponse getAiRecommendation(String requestId) {
        List<ScenarioResult> scenarios = scenarioRepository.findByRequestId(requestId);

        if (scenarios.size() < 3) {
            return new RecommendationResponse("NEED_MORE_DATA",
                    List.of("Rekomendacijai pateikti reikia visų 3 scenarijų duomenų."), "v1.0");
        }

        String prompt = preparePrompt(scenarios);

        // Kviečiame Gemini per adapterį
        String aiResponse = geminiAdapter.generateRoiRecommendation(prompt);

        try {
            // Išvalome AI atsakymą nuo ```json ... ``` blokų, jei tokie yra
            String cleanJson = aiResponse.replaceAll("```json", "").replaceAll("```", "").trim();
            return objectMapper.readValue(cleanJson, RecommendationResponse.class);
        } catch (Exception e) {
            // Jei JSON nepavyko suformuoti, grąžiname atsarginį variantą
            return new RecommendationResponse("NEED_MORE_DATA",
                    List.of("Nepavyko apdoroti AI rekomendacijos. Bandykite dar kartą."), "v1.0-error");
        }
    }
    // Pridėk prie esamo ScenarioService.java

    public RecommendationResponse generateAndSaveAiRecommendation(String requestId) {
        List<ScenarioResult> scenarios = scenarioRepository.findByRequestId(requestId);

        if (scenarios.size() < 3) {
            return new RecommendationResponse("NEED_MORE_DATA",
                    List.of("Reikia 3 scenarijų."), "v1.0");
        }

        // 1. Generuojame AI atsakymą
        String prompt = preparePrompt(scenarios);
        String aiResponse = geminiAdapter.generateRoiRecommendation(prompt);

        try {
            String cleanJson = aiResponse.replaceAll("```json", "").replaceAll("```", "").trim();
            RecommendationResponse dto = objectMapper.readValue(cleanJson, RecommendationResponse.class);

            // 2. IŠSAUGOJIMAS: Čia turėtum kviesti savo Repository,
            // kad įrašytų dto.getRecommendation() ir dto.getReasons() į DB.
            // Pvz: recommendationRepository.save(new RecommendationEntity(requestId, dto...));

            return dto;
        } catch (Exception e) {
            return new RecommendationResponse("ERROR", List.of("AI klaida"), "v1.0");
        }
    }

    private String preparePrompt(List<ScenarioResult> scenarios) {
        StringBuilder sb = new StringBuilder();
        sb.append("Esi automobilių pardavimo ekspertas. Išanalizuok šiuos 3 ROI scenarijus:\\n");

        for (ScenarioResult s : scenarios) {
            sb.append(String.format("- Tipas: %s, ROI: %s%%, Pelnas: %s EUR, Investicija: %s EUR\\n",
                    s.getScenarioType(), s.getRoi(), s.getProfit(),
                    (s.getPurchasePrice() + s.getRepairCost() + s.getLogisticsCost())));
        }

        sb.append("\\nPateik geriausią strategiją (SELL_AS_IS, REPAIR_THEN_SELL arba EXPORT) ir 3-5 trumpas priežastis.");
        sb.append("\\nAtsakymą grąžink TIK JSON formatu: {\"recommendation\": \"TYPE\", \"reasons\": [\"reason1\", \"reason2\"], \"version\": \"v1.0\"}");
        return sb.toString();
    }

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
                s.getCalculationId(),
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
                s.getCreatedAt(),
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