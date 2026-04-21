package com.motormasters.MotorMastersAI.defect.dto;

import java.util.List;

public class TextDefectResponse {

    private List<DetectedDefect> defects;
    private int totalFound;

    public TextDefectResponse() {}

    public TextDefectResponse(List<DetectedDefect> defects) {
        this.defects = defects;
        this.totalFound = defects != null ? defects.size() : 0;
    }

    public List<DetectedDefect> getDefects() { return defects; }
    public void setDefects(List<DetectedDefect> defects) {
        this.defects = defects;
        this.totalFound = defects != null ? defects.size() : 0;
    }

    public int getTotalFound() { return totalFound; }

    // ── Inner DTO ──────────────────────────────────────────────
    public static class DetectedDefect {
        private String type;        // canonical key, e.g. "rust"
        private String matchedPhrase; // phrase that triggered the match
        private String severity;    // LOW / MEDIUM / HIGH (rule-based heuristic)

        public DetectedDefect() {}

        public DetectedDefect(String type, String matchedPhrase, String severity) {
            this.type = type;
            this.matchedPhrase = matchedPhrase;
            this.severity = severity;
        }

        public String getType() { return type; }
        public void setType(String type) { this.type = type; }

        public String getMatchedPhrase() { return matchedPhrase; }
        public void setMatchedPhrase(String matchedPhrase) { this.matchedPhrase = matchedPhrase; }

        public String getSeverity() { return severity; }
        public void setSeverity(String severity) { this.severity = severity; }
    }
}