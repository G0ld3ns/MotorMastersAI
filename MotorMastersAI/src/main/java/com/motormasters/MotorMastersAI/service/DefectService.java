package com.motormasters.MotorMastersAI.service;

import com.motormasters.MotorMastersAI.adapter.GeminiAdapter;
import com.motormasters.MotorMastersAI.dto.DefectImpactItem;
import com.motormasters.MotorMastersAI.dto.DefectImpactResponse;
import com.motormasters.MotorMastersAI.model.DefectResult;
import com.motormasters.MotorMastersAI.repository.DefectRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.ArrayList;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DefectService {

    private final DefectRepository defectRepository;
    private final GeminiAdapter geminiAdapter;
    private final ObjectMapper objectMapper;

    public void addDefect(DefectResult defect) {
        defectRepository.save(defect);
    }

    public DefectResult analyzeWithGemini(String defectDescription, String requestId) {
        DefectResult defect = new DefectResult();
        defect.setRequestId(requestId);
        defect.setSource(DefectResult.Source.TEXT);

        try {
            String geminiResponse = geminiAdapter.analyzeDefects(defectDescription);

            String jsonStr = extractJson(geminiResponse);
            JsonNode json = objectMapper.readTree(jsonStr);

            defect.setType(json.path("type").asText("UNKNOWN"));
            defect.setSeverity(DefectResult.Severity.valueOf(
                    json.path("severity").asText("MEDIUM")));
            defect.setImpactUnknown(json.path("impactUnknown").asBoolean(false));

            try {
                String impactTypeStr = json.path("impactType").asText("UNKNOWN");
                defect.setImpactType(DefectResult.ImpactType.valueOf(impactTypeStr));
            } catch (IllegalArgumentException e) {
                defect.setImpactType(DefectResult.ImpactType.UNKNOWN);
            }

            if (!defect.getImpactUnknown()) {
                defect.setPriceImpactEur(json.path("priceImpactEur").asDouble(0.0));
                defect.setPriceImpactPct(json.path("priceImpactPct").asDouble(0.0));
            }

        } catch (Exception e) {
            e.printStackTrace();
            defect.setType("UNKNOWN");
            defect.setSeverity(DefectResult.Severity.MEDIUM);
            defect.setImpactType(DefectResult.ImpactType.UNKNOWN);
            defect.setImpactUnknown(true);
        }

        return defectRepository.save(defect);
    }

    /**
     * Analizuoja Gemini atsako masyvą ir sukuria kelis defektus atskirai
     */
    public List<DefectResult> analyzeMultipleDefectsWithGemini(String defectsDescription, String requestId) {
        List<DefectResult> results = new ArrayList<>();

        try {
            String geminiResponse = geminiAdapter.analyzeDefects(defectsDescription);
            String jsonStr = extractJson(geminiResponse);
            JsonNode json = objectMapper.readTree(jsonStr);

            // Jei tai yra masyvas, iteruoti per kiekvieną elementą
            if (json.isArray()) {
                for (JsonNode defectNode : json) {
                    DefectResult defect = createDefectFromNode(defectNode, requestId);
                    DefectResult saved = defectRepository.save(defect);
                    results.add(saved);
                    System.out.println("Defect analyzed: " + saved.getType() + " with severity: " + saved.getSeverity());
                }
            } else {
                // Jei tai vienas objektas, sutvarkyti jį
                DefectResult defect = createDefectFromNode(json, requestId);
                DefectResult saved = defectRepository.save(defect);
                results.add(saved);
                System.out.println("Defect analyzed: " + saved.getType() + " with severity: " + saved.getSeverity());
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return results;
    }

    /**
     * Sukuria DefectResult iš JsonNode
     */
    private DefectResult createDefectFromNode(JsonNode node, String requestId) {
        DefectResult defect = new DefectResult();
        defect.setRequestId(requestId);
        defect.setSource(DefectResult.Source.TEXT);

        defect.setType(node.path("type").asText("UNKNOWN"));
        defect.setImpactUnknown(node.path("impactUnknown").asBoolean(false));

        try {
            defect.setSeverity(DefectResult.Severity.valueOf(
                    node.path("severity").asText("MEDIUM")));
        } catch (IllegalArgumentException e) {
            defect.setSeverity(DefectResult.Severity.MEDIUM);
        }

        try {
            String impactTypeStr = node.path("impactType").asText("UNKNOWN");
            defect.setImpactType(DefectResult.ImpactType.valueOf(impactTypeStr));
        } catch (IllegalArgumentException e) {
            defect.setImpactType(DefectResult.ImpactType.UNKNOWN);
        }

        if (!defect.getImpactUnknown()) {
            defect.setPriceImpactEur(node.path("priceImpactEur").asDouble(0.0));
            defect.setPriceImpactPct(node.path("priceImpactPct").asDouble(0.0));
        }

        return defect;
    }

    public DefectImpactResponse getDefectImpact(String requestId) {
        List<DefectResult> defects = defectRepository.findByRequestId(requestId);

        List<DefectImpactItem> items = defects.stream()
                .map(this::toImpactItem)
                .collect(Collectors.toList());

        double totalEur = defects.stream()
                .filter(d -> !d.getImpactUnknown())
                .mapToDouble(DefectResult::getPriceImpactEur)
                .sum();

        double totalPct = defects.stream()
                .filter(d -> !d.getImpactUnknown())
                .mapToDouble(DefectResult::getPriceImpactPct)
                .sum();

        return new DefectImpactResponse(items, totalEur, totalPct);
    }

    public List<DefectResult> getDefectsByRequestId(String requestId) {
        return defectRepository.findByRequestId(requestId);
    }

    private String extractJson(String text) {
        // Jei pradedasi su [ (masyvu), grąžinti kaip yra
        int arrayStart = text.indexOf("[");
        if (arrayStart >= 0) {
            int arrayEnd = text.lastIndexOf("]") + 1;
            if (arrayEnd > arrayStart) {
                return text.substring(arrayStart, arrayEnd);
            }
        }

        // Jei pradedasi su { (objektu)
        int start = text.indexOf("{");
        int end = text.lastIndexOf("}") + 1;
        if (start >= 0 && end > start) {
            return text.substring(start, end);
        }
        return "{}";
    }

    private DefectImpactItem toImpactItem(DefectResult d) {
        return new DefectImpactItem(
                d.getType(),
                d.getSeverity().name(),
                d.getImpactUnknown() ? null : d.getPriceImpactEur(),
                d.getImpactUnknown() ? null : d.getPriceImpactPct(),
                d.getImpactUnknown(),
                d.getSource().name()
        );
    }
}