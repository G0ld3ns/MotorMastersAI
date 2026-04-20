package com.motormasters.MotorMastersAI.service;

import com.motormasters.MotorMastersAI.dto.AnalysisRequestDTO;
import com.motormasters.MotorMastersAI.dto.AnalysisResultDTO;
import com.motormasters.MotorMastersAI.dto.AnalysisScenarioDTO;
import com.motormasters.MotorMastersAI.entity.AnalysisRequest;
import com.motormasters.MotorMastersAI.model.DefectResult;
import com.motormasters.MotorMastersAI.repository.AnalysisRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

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
    request.setPurchasePrice(dto.getPurchasePrice());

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

  public void deleteAnalysisScenario(String requestId) {
    deleteAnalysisRequest(requestId);
  }

  public List<AnalysisScenarioDTO> getAllScenarios() {
    List<AnalysisRequest> requests = repository.findAll();
    return requests.stream()
        .map(this::convertToScenarioDTO)
        .collect(Collectors.toList());
  }

  public void deleteAnalysisRequest(String requestId) {
    var request = repository.findByRequestId(requestId);
    if (request.isPresent()) {
      repository.delete(request.get());
    } else {
      throw new IllegalArgumentException("Analysis request not found with ID: " + requestId);
    }
  }

  public AnalysisScenarioDTO getAnalysisScenario(String requestId) {
    var request = repository.findByRequestId(requestId);
    if (request.isEmpty()) {
      throw new IllegalArgumentException("Analysis request not found with ID: " + requestId);
    }
    return convertToScenarioDTO(request.get());
  }

  private AnalysisScenarioDTO convertToScenarioDTO(AnalysisRequest request) {
    // Calculate income for the scenario
    Integer income = 0;
    if (request.getAveragePrice() != null && request.getPurchasePrice() != null) {
      Double repairCosts = request.getRepairCosts() != null ? request.getRepairCosts() : 0.0;
      income = Math.max(0, request.getAveragePrice() - request.getPurchasePrice() - repairCosts.intValue());
    }

    return new AnalysisScenarioDTO(
        request.getRequestId(),
        request.getVin(),
        request.getMake(),
        request.getModel(),
        request.getYear(),
        request.getMileage(),
        request.getFuelType(),
        request.getDefects(),
        request.getAveragePrice(),
        request.getPurchasePrice(),
        request.getRepairCosts(),
        income,
        request.getStatus(),
        request.getCreatedAt()
    );
  }
}
