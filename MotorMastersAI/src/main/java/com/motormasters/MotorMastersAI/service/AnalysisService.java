package com.motormasters.MotorMastersAI.service;

import com.motormasters.MotorMastersAI.dto.AnalysisRequestDTO;
import com.motormasters.MotorMastersAI.entity.AnalysisRequest;
import com.motormasters.MotorMastersAI.repository.AnalysisRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AnalysisService {

  private final AnalysisRequestRepository repository;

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

    triggerGeminiAsync(request.getRequestId());

    return request.getRequestId();
  }

  @Async
  public void triggerGeminiAsync(String requestId) {

    // Mock Gemini request
    var data = "Mock Gemini analysis request for id " + requestId;

    System.out.println(data);

    // Čia vėliau bus GeminiAdapter
  }
}