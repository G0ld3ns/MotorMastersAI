package com.motormasters.MotorMastersAI.defect;

import com.motormasters.MotorMastersAI.defect.dto.TextDefectRequest;
import com.motormasters.MotorMastersAI.defect.dto.TextDefectResponse;
import com.motormasters.MotorMastersAI.defect.dto.TextDefectResponse.DetectedDefect;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class DefectServiceIntegrationTest {

    private TextDefectService defectService;

    @BeforeEach
    void setUp() {
        DefectSynonymDictionary dictionary = new DefectSynonymDictionary();
        defectService = new TextDefectService(dictionary);
    }

    @Test
    @DisplayName("SCRUM-41-TEST-01: grąžina defektų sąrašą su severity")
    void test01_returnsDefectListWithSeverity() {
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

    @Test
    @DisplayName("SCRUM-41-TEST-02: atpažįsta visus 10 rūdžių sinonimų")
    void test02_recognizesAllTenRustSynonyms() {
        List<String> synonyms = List.of(
                "rūdys", "rūdžių", "rūdijęs", "rūdija",
                "surūdijęs", "surūdijusi",
                "korozija", "korozijos", "koroduojantis", "koroduoja"
        );

        int recognized = 0;
        for (String synonym : synonyms) {
            TextDefectResponse response = defectService.analyzeText(new TextDefectRequest(synonym));
            if (response.getTotalFound() > 0) {
                recognized++;
            }
        }

        assertThat(recognized)
                .as("Turi atpažinti visus 10 sinonimų, atpažinta: %d/10", recognized)
                .isEqualTo(10);
    }

    @Test
    @DisplayName("SCRUM-41-TEST-03: grąžina tuščią sąrašą kai defektų nėra")
    void test03_returnsEmptyListWhenNoDefectsFound() {
        TextDefectRequest request = new TextDefectRequest(
                "Mašina geroje būklėje, juda sklandžiai, nėra jokių problemų."
        );

        TextDefectResponse response = defectService.analyzeText(request);

        assertThat(response.getTotalFound())
                .as("totalFound turi būti 0")
                .isEqualTo(0);

        assertThat(response.getDefects())
                .as("Defektų sąrašas turi būti tuščias")
                .isEmpty();
    }
}
