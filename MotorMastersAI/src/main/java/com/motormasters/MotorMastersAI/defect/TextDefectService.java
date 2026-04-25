package com.motormasters.MotorMastersAI.defect;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.motormasters.MotorMastersAI.adapter.GeminiAdapter;
import com.motormasters.MotorMastersAI.defect.dto.TextDefectRequest;
import com.motormasters.MotorMastersAI.defect.dto.TextDefectResponse;
import com.motormasters.MotorMastersAI.defect.dto.TextDefectResponse.DetectedDefect;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class TextDefectService {

    private final GeminiAdapter geminiAdapter;
    private final ObjectMapper objectMapper;

    public TextDefectService(GeminiAdapter geminiAdapter, ObjectMapper objectMapper) {
        this.geminiAdapter = geminiAdapter;
        this.objectMapper = objectMapper;
    }

    public TextDefectResponse analyzeText(TextDefectRequest request) {
        String raw = geminiAdapter.analyzeListingText(request.getText());
        List<DetectedDefect> defects = parseDefects(raw);
        return new TextDefectResponse(defects);
    }

    private List<DetectedDefect> parseDefects(String raw) {
        List<DetectedDefect> defects = new ArrayList<>();
        if (raw == null || raw.isBlank()) return defects;

        try {
            // Strip markdown code fences if Gemini wraps in ```json ... ```
            String json = raw.strip();
            if (json.startsWith("```")) {
                json = json.replaceAll("^```[a-zA-Z]*\\n?", "").replaceAll("```$", "").strip();
            }

            int start = json.indexOf("[");
            int end = json.lastIndexOf("]") + 1;
            if (start < 0 || end <= start) return defects;
            json = json.substring(start, end);

            JsonNode array = objectMapper.readTree(json);
            if (!array.isArray()) return defects;

            for (JsonNode node : array) {
                String type = node.path("type").asText("unknown");
                String matchedPhrase = node.path("matchedPhrase").asText("");
                String severity = node.path("severity").asText("LOW").toUpperCase();
                if (!severity.matches("HIGH|MEDIUM|LOW")) severity = "LOW";
                defects.add(new DetectedDefect(type, matchedPhrase, severity));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return defects;
    }
}
