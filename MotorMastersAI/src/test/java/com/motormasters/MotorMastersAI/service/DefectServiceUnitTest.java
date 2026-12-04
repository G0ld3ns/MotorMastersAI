package com.motormasters.MotorMastersAI.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.motormasters.MotorMastersAI.adapter.GeminiAdapter;
import com.motormasters.MotorMastersAI.model.DefectResult;
import com.motormasters.MotorMastersAI.repository.DefectRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class DefectServiceUnitTest {
    private static final String DESCRIPTION = "Scratches and dents";
    private static final String REQUEST_ID = "request-1";
    private DefectRepository repository;
    private GeminiAdapter gemini;
    private DefectService service;

    @BeforeEach
    void setUp() {
        repository = mock(DefectRepository.class);
        gemini = mock(GeminiAdapter.class);
        service = new DefectService(repository, gemini, new ObjectMapper());
    }

    private List<DefectResult> analyze(String json) {
        when(gemini.analyzeDefects(DESCRIPTION)).thenReturn(json);
        return service.analyzeMultipleDefectsWithGemini(DESCRIPTION, REQUEST_ID);
    }

    private void saveReturnsInput() {
        when(repository.save(any(DefectResult.class))).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void parsesArrayAndSavesEachDefectInOrder() {
        saveReturnsInput();
        List<DefectResult> result = analyze("""
                ```json
                [{"type":"SCRATCH","severity":"LOW","impactType":"BODY","priceImpactEur":150,"priceImpactPct":2},
                 {"type":"DENT","severity":"HIGH","impactType":"BODY","impactUnknown":true}]
                ```
                """);
        assertEquals(2, result.size());
        ArgumentCaptor<DefectResult> captor = ArgumentCaptor.forClass(DefectResult.class);
        verify(repository, times(2)).save(captor.capture());
        assertSame(captor.getAllValues().getFirst(), result.getFirst());
        assertSame(captor.getAllValues().get(1), result.get(1));
        DefectResult first = result.getFirst();
        assertEquals("SCRATCH", first.getType());
        assertEquals(DefectResult.Severity.LOW, first.getSeverity());
        assertEquals(DefectResult.ImpactType.BODY, first.getImpactType());
        assertFalse(first.getImpactUnknown());
        assertEquals(150.0, first.getPriceImpactEur(), 0.0001);
        assertEquals(2.0, first.getPriceImpactPct(), 0.0001);
        DefectResult second = result.get(1);
        assertEquals("DENT", second.getType());
        assertEquals(DefectResult.Severity.HIGH, second.getSeverity());
        assertTrue(second.getImpactUnknown());
        assertNull(second.getPriceImpactEur());
        assertNull(second.getPriceImpactPct());
        for (DefectResult defect : result) {
            assertEquals(REQUEST_ID, defect.getRequestId());
            assertEquals(DefectResult.Source.TEXT, defect.getSource());
        }
        verify(gemini).analyzeDefects(DESCRIPTION);
    }

    @Test
    void parsesSingleObjectAndReturnsSavedEntity() {
        DefectResult saved = new DefectResult();
        saved.setDefectId("saved-id");
        saved.setType("RUST");
        saved.setSeverity(DefectResult.Severity.MEDIUM);
        when(repository.save(any(DefectResult.class))).thenReturn(saved);
        List<DefectResult> result = analyze("""
                {"type":"RUST","impactType":"BODY","priceImpactEur":300}
                """);
        assertEquals(1, result.size());
        assertSame(saved, result.getFirst());
        ArgumentCaptor<DefectResult> captor = ArgumentCaptor.forClass(DefectResult.class);
        verify(repository).save(captor.capture());
        DefectResult input = captor.getValue();
        assertEquals("RUST", input.getType());
        assertEquals(REQUEST_ID, input.getRequestId());
        assertEquals(DefectResult.Source.TEXT, input.getSource());
        assertEquals(DefectResult.Severity.MEDIUM, input.getSeverity());
        assertEquals(DefectResult.ImpactType.BODY, input.getImpactType());
        assertEquals(300.0, input.getPriceImpactEur(), 0.0001);
        assertEquals(0.0, input.getPriceImpactPct(), 0.0001);
    }

    @Test
    void unknownEnumsUseExistingDefaults() {
        saveReturnsInput();
        DefectResult result = analyze("{\"severity\":\"INVALID\",\"impactType\":\"INVALID\"}").getFirst();
        assertEquals("UNKNOWN", result.getType());
        assertEquals(DefectResult.Severity.MEDIUM, result.getSeverity());
        assertEquals(DefectResult.ImpactType.UNKNOWN, result.getImpactType());
        assertFalse(result.getImpactUnknown());
        assertEquals(0.0, result.getPriceImpactEur(), 0.0001);
        assertEquals(0.0, result.getPriceImpactPct(), 0.0001);
    }

    @Test
    void emptyArrayDoesNotSaveDefects() {
        assertTrue(analyze("[]").isEmpty());
        verifyNoInteractions(repository);
    }

    @Test
    void malformedJsonDoesNotSaveDefects() {
        assertTrue(analyze("{invalid}").isEmpty());
        verifyNoInteractions(repository);
    }

    @Test
    void plainTextUsesOriginalUnknownDefectFallback() {
        saveReturnsInput();
        List<DefectResult> result = analyze("no JSON in response");
        assertEquals(1, result.size());
        assertEquals("UNKNOWN", result.getFirst().getType());
        assertEquals(DefectResult.ImpactType.UNKNOWN, result.getFirst().getImpactType());
        verify(repository).save(any(DefectResult.class));
    }

    @Test
    void geminiFailureReturnsEmptyList() {
        when(gemini.analyzeDefects(DESCRIPTION)).thenThrow(new IllegalStateException("offline"));
        assertTrue(service.analyzeMultipleDefectsWithGemini(DESCRIPTION, REQUEST_ID).isEmpty());
        verifyNoInteractions(repository);
    }

    @Test
    void repositoryFailurePreservesAlreadySavedResults() {
        when(repository.save(any(DefectResult.class)))
                .thenAnswer(invocation -> invocation.getArgument(0))
                .thenThrow(new IllegalStateException("database unavailable"));
        List<DefectResult> result = analyze("[{\"type\":\"FIRST\"},{\"type\":\"SECOND\"},{\"type\":\"THIRD\"}]");
        assertEquals(1, result.size());
        assertEquals("FIRST", result.getFirst().getType());
        verify(repository, times(2)).save(any(DefectResult.class));
    }
}
