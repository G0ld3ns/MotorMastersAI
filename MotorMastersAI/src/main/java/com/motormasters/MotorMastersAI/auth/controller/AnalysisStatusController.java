package com.motormastersai.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import com.motormastersai.service.AnalysisStatusService;

@RestController
@RequestMapping("/analysis")
@RequiredArgsConstructor
public class AnalysisStatusController {

    private final AnalysisStatusService analysisStatusService;

    @GetMapping("/{requestId}/status")
    public String getStatus(@PathVariable Long requestId) {
        return analysisStatusService.getStatus(requestId);
    }

    @PostMapping("/{requestId}/retry")
    public void retryAnalysis(@PathVariable Long requestId) {
        analysisStatusService.retryAnalysis(requestId);
    }
}