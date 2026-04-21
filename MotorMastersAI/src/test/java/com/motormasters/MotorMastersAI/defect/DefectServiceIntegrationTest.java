package com.motormasters.MotorMastersAI.defect;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.motormasters.MotorMastersAI.adapter.GeminiAdapter;
import com.motormasters.MotorMastersAI.defect.dto.TextDefectRequest;
import com.motormasters.MotorMastersAI.defect.dto.TextDefectResponse;
import com.motormasters.MotorMastersAI.defect.dto.TextDefectResponse.DetectedDefect;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class DefectServiceIntegrationTest {

    private TextDefectService defectService;
    private GeminiAdapter geminiAdapter;

    @BeforeEach
    void setUp() {
        geminiAdapter = mock(GeminiAdapter.class);
        defectService = new TextDefectService(geminiAdapter, new ObjectMapper());
    }

    // ── SCRUM-41-TEST-01 ──────────────────────────────────────────
    @Test
    @DisplayName("SCRUM-41-TEST-01: grąžina defektų sąrašą su severity")
    void test01_returnsDefectListWithSeverity() {
        when(geminiAdapter.analyzeListingText(anyString())).thenReturn(
            "[{\"type\":\"rust\",\"matchedPhrase\":\"rūdys\",\"severity\":\"MEDIUM\"}," +
            "{\"type\":\"dent\",\"matchedPhrase\":\"įlenkimas\",\"severity\":\"MEDIUM\"}," +
            "{\"type\":\"scratch\",\"matchedPhrase\":\"įbrėžimas\",\"severity\":\"LOW\"}]"
        );

        TextDefectRequest request = new TextDefectRequest(
                "Automobilio apačioje matomos rūdys, kapote yra įlenkimas ir įbrėžimas"
        );

        TextDefectResponse response = defectService.analyzeText(request);

        assertThat(response.getTotalFound())
                .as("Turi rasti bent 3 defektus")
                .isGreaterThanOrEqualTo(3);

        List<String> types = response.getDefects().stream()
                .map(DetectedDefect::getType)
                .toList();

        assertThat(types).contains("rust", "dent", "scratch");

        response.getDefects().forEach(d ->
                assertThat(d.getSeverity())
                        .as("Defektas [%s] turi turėti severity", d.getType())
                        .isIn("HIGH", "MEDIUM", "LOW")
        );
    }

    // ── SCRUM-41-TEST-02 ──────────────────────────────────────────
    @Test
    @DisplayName("SCRUM-41-TEST-02: atpažįsta sinonimus per Gemini")
    void test02_recognizesSynonymsViaGemini() {
        when(geminiAdapter.analyzeListingText(anyString())).thenReturn(
            "[{\"type\":\"rust\",\"matchedPhrase\":\"rūdys\",\"severity\":\"MEDIUM\"}]"
        );

        TextDefectResponse response = defectService.analyzeText(new TextDefectRequest("rūdys"));

        assertThat(response.getTotalFound()).isGreaterThan(0);
        assertThat(response.getDefects().get(0).getType()).isEqualTo("rust");
    }

    // ── SCRUM-41-TEST-03 ──────────────────────────────────────────
    @Test
    @DisplayName("SCRUM-41-TEST-03: grąžina tuščią sąrašą kai defektų nėra")
    void test03_returnsEmptyListWhenNoDefectsFound() {
        when(geminiAdapter.analyzeListingText(anyString())).thenReturn("[]");

        TextDefectRequest request = new TextDefectRequest(
                "Mašina geroje būklėje, juda sklandžiai, nėra jokių problemų."
        );

        TextDefectResponse response = defectService.analyzeText(request);

        assertThat(response.getTotalFound()).isEqualTo(0);
        assertThat(response.getDefects()).isEmpty();
    }
}
