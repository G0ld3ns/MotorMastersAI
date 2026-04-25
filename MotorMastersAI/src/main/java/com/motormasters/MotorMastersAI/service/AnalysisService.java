package com.motormasters.MotorMastersAI.service;

import com.motormasters.MotorMastersAI.defect.TextDefectService;
import com.motormasters.MotorMastersAI.defect.dto.TextDefectRequest;
import com.motormasters.MotorMastersAI.defect.dto.TextDefectResponse;
import com.motormasters.MotorMastersAI.dto.AnalysisRequestDTO;
import com.motormasters.MotorMastersAI.dto.AnalysisResultDTO;
import com.motormasters.MotorMastersAI.dto.AnalysisScenarioDTO;
import com.motormasters.MotorMastersAI.entity.AnalysisRequest;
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
  private final TextDefectService textDefectService;

  public String createAnalysisRequest(AnalysisRequestDTO dto) {

    AnalysisRequest request = new AnalysisRequest();
    request.setVin(dto.getVin());
    request.setMake(dto.getMake());
    request.setModel(dto.getModel());
    request.setYear(dto.getYear());
    request.setMileage(dto.getMileage());
    request.setFuelType(dto.getFuelType());
    request.setDescription(dto.getDescription());
    request.setPurchasePrice(dto.getPurchasePrice());

    repository.save(request);

    triggerAnalysisAsync(request.getRequestId(), dto.getDescription());

    return request.getRequestId();
  }

  @Async
  public void triggerAnalysisAsync(String requestId, String description) {
    if (description == null || description.isBlank()) return;

    TextDefectResponse textResult = textDefectService.analyzeText(new TextDefectRequest(description));

    if (textResult.getDefects().isEmpty()) return;

    String defectSummary = textResult.getDefects().stream()
        .map(d -> d.getType() + " (" + d.getMatchedPhrase() + ")")
        .collect(Collectors.joining(", "));

    defectService.analyzeMultipleDefectsWithGemini(defectSummary, requestId);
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
        request.getDescription(),
        defectImpact.getDefects(),
        defectImpact.getTotalImpactEur(),
        defectImpact.getTotalImpactPct()
    );
  }

  public void deleteAnalysisScenario(String requestId) {
    deleteAnalysisRequest(requestId);
  }

  public List<AnalysisScenarioDTO> getAllScenarios() {
      List<AnalysisRequest> requests = repository.findAllByOrderByCreatedAtDesc();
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
        request.getDescription(),
        request.getAveragePrice(),
        request.getPurchasePrice(),
        request.getRepairCosts(),
        income,
        request.getStatus(),
        request.getCreatedAt()
    );
  }
}
