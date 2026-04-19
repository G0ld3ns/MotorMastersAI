package com.motormasters.MotorMastersAI.service;

import com.motormasters.MotorMastersAI.dto.AnalysisRequestDTO;
import com.motormasters.MotorMastersAI.dto.AnalysisResultDTO;
import com.motormasters.MotorMastersAI.entity.AnalysisRequest;
import com.motormasters.MotorMastersAI.model.DefectResult;
import com.motormasters.MotorMastersAI.repository.AnalysisRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AnalysisService {

  private final AnalysisRequestRepository repository;
  private final DefectService defectService;

  public String createAnalysisRequest(AnalysisRequestDTO dto) {

    AnalysisRequest request = new AnalysisRequest();

    request.setVin(dto.getVin());
    request.setMake(dto.getMake());
    request.setModel(dto.getModel());
    request.setYear(dto.getYear());
    request.setMileage(dto.getMileage());
    request.setFuelType(dto.getFuelType());
    request.setDefects(dto.getDefects());

    repository.save(request);

    triggerGeminiAsync(request.getRequestId(), request.getDefects());

    return request.getRequestId();
  }

  @Async
  public void triggerGeminiAsync(String requestId, String defectsDescription) {
    if (defectsDescription != null && !defectsDescription.isEmpty()) {
      // Analizuoti visus defektus per Gemini ir sukurti atskirus įrašus
      defectService.analyzeMultipleDefectsWithGemini(defectsDescription, requestId);
    }
  }

  public AnalysisResultDTO getAnalysisResult(String requestId) {
    var analysisRequest = repository.findByRequestId(requestId);
    
    if (analysisRequest.isEmpty()) {
      throw new IllegalArgumentException("Analysis request not found with ID: " + requestId);
    }
    
    AnalysisRequest request = analysisRequest.get();
    var defectImpact = defectService.getDefectImpact(requestId);
    
    return new AnalysisResultDTO(
        request.getRequestId(),
        request.getVin(),
        request.getMake(),
        request.getModel(),
        request.getYear(),
        request.getMileage(),
        request.getFuelType(),
        request.getDefects(),
        defectImpact.getDefects(),
        defectImpact.getTotalImpactEur(),
        defectImpact.getTotalImpactPct()
    );
  }
}

