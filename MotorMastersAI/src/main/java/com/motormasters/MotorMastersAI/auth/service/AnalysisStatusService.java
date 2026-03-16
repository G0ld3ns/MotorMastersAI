package com.motormastersai.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.motormastersai.repository.AnalysisRepository;
import com.motormastersai.model.AnalysisRequest;

@Service
@RequiredArgsConstructor
public class AnalysisStatusService {

    private final AnalysisRepository analysisRepository;

    public String getStatus(Long requestId) {

        AnalysisRequest request = analysisRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Analysis not found"));

        return request.getStatus();
    }

    public void retryAnalysis(Long requestId) {

        AnalysisRequest request = analysisRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Analysis not found"));

        request.setStatus("Queued");
        analysisRepository.save(request);
    }
}