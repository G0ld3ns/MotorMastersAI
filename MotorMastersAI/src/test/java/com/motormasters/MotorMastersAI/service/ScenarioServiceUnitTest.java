package com.motormasters.MotorMastersAI.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.motormasters.MotorMastersAI.adapter.GeminiAdapter;
import com.motormasters.MotorMastersAI.dto.RecommendationResponse;
import com.motormasters.MotorMastersAI.dto.ScenarioRequest;
import com.motormasters.MotorMastersAI.dto.ScenarioResponse;
import com.motormasters.MotorMastersAI.model.ScenarioResult;
import com.motormasters.MotorMastersAI.repository.ScenarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class ScenarioServiceUnitTest {
    private static final String REQUEST_ID = "request-1";
    private ScenarioRepository repository;
    private GeminiAdapter gemini;
    private ScenarioService service;

    @BeforeEach
    void setUp() {
        repository = mock(ScenarioRepository.class);
        gemini = mock(GeminiAdapter.class);
        service = new ScenarioService(repository, gemini, new ObjectMapper());
    }

    private ScenarioRequest request(String type, Double revenue, Double purchase,
                                    Double repair, Double logistics) {
        ScenarioRequest request = new ScenarioRequest();
        request.setRequestId(REQUEST_ID);
        request.setScenarioType(type);
        request.setRevenue(revenue);
        request.setPurchasePrice(purchase);
        request.setRepairCost(repair);
        request.setLogisticsCost(logistics);
        request.setConfidence(0.8);
        return request;
    }

    private ScenarioResponse calculate(ScenarioRequest request) {
        when(repository.save(any(ScenarioResult.class))).thenAnswer(invocation -> {
            ScenarioResult result = invocation.getArgument(0);
            result.setId(42L);
            return result;
        });
        ScenarioResponse response = service.calculate(request);
        ArgumentCaptor<ScenarioResult> captor = ArgumentCaptor.forClass(ScenarioResult.class);
        verify(repository).save(captor.capture());
        assertEquals(captor.getValue().getCalculationId(), response.getCalculationId());
        assertDoesNotThrow(() -> UUID.fromString(response.getCalculationId()));
        assertEquals(Long.valueOf(42L), response.getId());
        assertEquals(REQUEST_ID, response.getRequestId());
        assertEquals(request.getScenarioType(), response.getScenarioType());
        assertEquals(request.getRevenue(), response.getRevenue());
        assertEquals(request.getPurchasePrice(), response.getPurchasePrice());
        assertEquals(request.getConfidence(), response.getConfidence());
        assertEquals(response.getStatus(), captor.getValue().getStatus().name());
        assertEquals(response.getProfit(), captor.getValue().getProfit());
        assertEquals(response.getRoi(), captor.getValue().getRoi());
        assertEquals(response.getRepairCost(), captor.getValue().getRepairCost());
        assertEquals(response.getLogisticsCost(), captor.getValue().getLogisticsCost());
        assertEquals(response.getMissingComponents(), captor.getValue().getMissingComponents());
        return response;
    }

    private void assertComplete(ScenarioResponse result, double repair, double logistics,
                                double profit, double roi) {
        assertEquals("COMPLETE", result.getStatus());
        assertTrue(result.getMissingComponents().isEmpty());
        assertEquals(repair, result.getRepairCost(), 0.0001);
        assertEquals(logistics, result.getLogisticsCost(), 0.0001);
        assertEquals(profit, result.getProfit(), 0.0001);
        assertEquals(roi, result.getRoi(), 0.0001);
    }

    @Test
    void sellAsIsDoesNotRequireRepairOrLogistics() {
        assertComplete(calculate(request("SELL_AS_IS", 1500.0, 1000.0, null, null)),
                0, 0, 500, 50);
    }

    @Test
    void sellAsIsIgnoresProvidedRepairAndLogistics() {
        assertComplete(calculate(request("SELL_AS_IS", 1500.0, 1000.0, 200.0, 100.0)),
                0, 0, 500, 50);
    }

    @Test
    void repairThenSellIncludesRepairButNotLogistics() {
        assertComplete(calculate(request("REPAIR_THEN_SELL", 1500.0, 1000.0, 200.0, 100.0)),
                200, 0, 300, 25);
    }

    @Test
    void exportIncludesBothCostsAndRoundsRoi() {
        assertComplete(calculate(request("EXPORT", 1500.0, 1000.0, 200.0, 100.0)),
                200, 100, 200, 15.4);
    }

    @Test
    void zeroInvestmentReturnsZeroRoi() {
        assertComplete(calculate(request("SELL_AS_IS", 500.0, 0.0, null, null)),
                0, 0, 500, 0);
    }

    @Test
    void lossProducesNegativeRoi() {
        assertComplete(calculate(request("SELL_AS_IS", 900.0, 1000.0, null, null)),
                0, 0, -100, -10);
    }

    @Test
    void profitIsRoundedToTwoDecimals() {
        assertComplete(calculate(request("SELL_AS_IS", 1333.456, 1000.0, null, null)),
                0, 0, 333.46, 33.3);
    }

    @Test
    void incompleteExportReportsAllMissingFields() {
        ScenarioResponse result = calculate(request("EXPORT", null, null, null, null));
        assertEquals("INCOMPLETE", result.getStatus());
        assertEquals(List.of("revenue", "purchasePrice", "repairCost", "logisticsCost"),
                result.getMissingComponents());
        assertNull(result.getProfit());
        assertNull(result.getRoi());
    }

    @Test
    void incompleteRepairScenarioDoesNotRequireLogistics() {
        ScenarioResponse result = calculate(request("REPAIR_THEN_SELL", 1500.0, 1000.0, null, null));
        assertEquals("INCOMPLETE", result.getStatus());
        assertEquals(List.of("repairCost"), result.getMissingComponents());
    }

    @Test
    void incompleteSellAsIsReportsMissingPurchasePrice() {
        ScenarioResponse result = calculate(request("SELL_AS_IS", 1500.0, null, null, null));
        assertEquals("INCOMPLETE", result.getStatus());
        assertEquals(List.of("purchasePrice"), result.getMissingComponents());
    }

    private List<ScenarioResult> scenarios() {
        return List.of(scenario(ScenarioResult.ScenarioType.SELL_AS_IS),
                scenario(ScenarioResult.ScenarioType.REPAIR_THEN_SELL),
                scenario(ScenarioResult.ScenarioType.EXPORT));
    }

    private ScenarioResult scenario(ScenarioResult.ScenarioType type) {
        ScenarioResult result = new ScenarioResult();
        result.setScenarioType(type);
        result.setPurchasePrice(1000.0);
        result.setRepairCost(100.0);
        result.setLogisticsCost(50.0);
        result.setProfit(200.0);
        result.setRoi(17.4);
        return result;
    }

    private RecommendationResponse recommend(boolean generateAndSave) {
        return generateAndSave ? service.generateAndSaveAiRecommendation(REQUEST_ID)
                : service.getAiRecommendation(REQUEST_ID);
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void insufficientScenariosDoNotCallGemini(boolean generateAndSave) {
        when(repository.findByRequestId(REQUEST_ID)).thenReturn(scenarios().subList(0, 2));
        RecommendationResponse expected = new RecommendationResponse("NEED_MORE_DATA",
                List.of(generateAndSave ? "Reikia 3 scenarijų."
                        : "Rekomendacijai pateikti reikia visų 3 scenarijų duomenų."), "v1.0");
        assertEquals(expected, recommend(generateAndSave));
        verifyNoInteractions(gemini);
        verify(repository, never()).save(any());
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void parsesGeminiResponseWithMarkdownFences(boolean generateAndSave) {
        when(repository.findByRequestId(REQUEST_ID)).thenReturn(scenarios());
        when(gemini.generateRoiRecommendation(anyString())).thenReturn("""
                ```json
                {"recommendation":"EXPORT","reasons":["Didesnis pelnas"],"version":"v1.0"}
                ```
                """);
        assertEquals(new RecommendationResponse("EXPORT", List.of("Didesnis pelnas"), "v1.0"),
                recommend(generateAndSave));
        ArgumentCaptor<String> prompt = ArgumentCaptor.forClass(String.class);
        verify(gemini).generateRoiRecommendation(prompt.capture());
        assertTrue(prompt.getValue().contains("SELL_AS_IS"));
        assertTrue(prompt.getValue().contains("REPAIR_THEN_SELL"));
        assertTrue(prompt.getValue().contains("EXPORT"));
        verify(repository, never()).save(any());
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void malformedJsonReturnsOriginalFallback(boolean generateAndSave) {
        when(repository.findByRequestId(REQUEST_ID)).thenReturn(scenarios());
        when(gemini.generateRoiRecommendation(anyString())).thenReturn("{invalid}");
        RecommendationResponse expected = generateAndSave
                ? new RecommendationResponse("ERROR", List.of("AI klaida"), "v1.0")
                : new RecommendationResponse("NEED_MORE_DATA",
                List.of("Nepavyko apdoroti AI rekomendacijos. Bandykite dar kartą."), "v1.0-error");
        assertEquals(expected, recommend(generateAndSave));
        verify(repository, never()).save(any());
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void adapterFailurePropagatesAsInOriginalCode(boolean generateAndSave) {
        when(repository.findByRequestId(REQUEST_ID)).thenReturn(scenarios());
        when(gemini.generateRoiRecommendation(anyString())).thenThrow(new IllegalStateException("offline"));
        assertEquals("offline", assertThrows(IllegalStateException.class,
                () -> recommend(generateAndSave)).getMessage());
        verify(repository, never()).save(any());
    }
}
