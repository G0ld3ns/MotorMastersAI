package com.motormasters.MotorMastersAI.defect;

import com.motormasters.MotorMastersAI.defect.dto.TextDefectRequest;
import com.motormasters.MotorMastersAI.defect.dto.TextDefectResponse;
import com.motormasters.MotorMastersAI.defect.dto.TextDefectResponse.DetectedDefect;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class DefectService {

    private final DefectSynonymDictionary dictionary;

    // Defect types considered HIGH severity
    private static final Set<String> HIGH_SEVERITY = Set.of(
            "engine_issue", "transmission_issue", "crack", "windshield_damage"
    );
    // MEDIUM severity
    private static final Set<String> MEDIUM_SEVERITY = Set.of(
            "rust", "dent", "paint_damage", "tire_wear"
    );

    public DefectService(DefectSynonymDictionary dictionary) {
        this.dictionary = dictionary;
    }

    /**
     * Analyzes the listing text and returns detected defects with severity.
     */
    public TextDefectResponse analyzeText(TextDefectRequest request) {
        Map<String, String> matches = dictionary.findMatches(request.getText());

        List<DetectedDefect> defects = new ArrayList<>();
        for (Map.Entry<String, String> entry : matches.entrySet()) {
            String type = entry.getKey();
            String phrase = entry.getValue();
            String severity = resolveSeverity(type);
            defects.add(new DetectedDefect(type, phrase, severity));
        }

        // Sort: HIGH first, then MEDIUM, then LOW
        defects.sort(Comparator.comparingInt(d -> severityOrder(d.getSeverity())));

        return new TextDefectResponse(defects);
    }

    private String resolveSeverity(String type) {
        if (HIGH_SEVERITY.contains(type)) return "HIGH";
        if (MEDIUM_SEVERITY.contains(type)) return "MEDIUM";
        return "LOW";
    }

    private int severityOrder(String severity) {
        return switch (severity) {
            case "HIGH" -> 0;
            case "MEDIUM" -> 1;
            default -> 2;
        };
    }
}