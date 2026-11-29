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
    private final GeminiAdapter geminiAdapter;
    private final ObjectMapper objectMapper;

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
            ScenarioCalculator.complete(request, type, result);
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
        return generateRecommendation(requestId,
                new RecommendationResponse("NEED_MORE_DATA",
                        List.of("Rekomendacijai pateikti reikia visų 3 scenarijų duomenų."), "v1.0"),
                new RecommendationResponse("NEED_MORE_DATA",
                        List.of("Nepavyko apdoroti AI rekomendacijos. Bandykite dar kartą."), "v1.0-error"));
    }

    public RecommendationResponse generateAndSaveAiRecommendation(String requestId) {
        return generateRecommendation(requestId,
                new RecommendationResponse("NEED_MORE_DATA", List.of("Reikia 3 scenarijų."), "v1.0"),
                new RecommendationResponse("ERROR", List.of("AI klaida"), "v1.0"));
    }

    private RecommendationResponse generateRecommendation(String requestId,
            RecommendationResponse insufficientData, RecommendationResponse invalidResponse) {
        List<ScenarioResult> scenarios = scenarioRepository.findByRequestId(requestId);
        if (scenarios.size() < 3) {
            return insufficientData;
        }

        String prompt = preparePrompt(scenarios);
        String aiResponse = geminiAdapter.generateRoiRecommendation(prompt);

        try {
            String cleanJson = aiResponse.replaceAll("```json", "").replaceAll("```", "").trim();
            return objectMapper.readValue(cleanJson, RecommendationResponse.class);
        } catch (Exception e) {
            return invalidResponse;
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