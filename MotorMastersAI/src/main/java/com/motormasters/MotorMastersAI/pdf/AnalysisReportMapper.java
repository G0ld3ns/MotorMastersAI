// src/main/java/com/motormasters/MotorMastersAI/pdf/AnalysisReportMapper.java
package com.motormasters.MotorMastersAI.pdf;

import com.motormasters.MotorMastersAI.analysis.Analysis;
import com.motormasters.MotorMastersAI.analysis.AnalysisRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
@RequiredArgsConstructor
public class AnalysisReportMapper {

    private final AnalysisRepository analysisRepository;

    public AnalysisReport findById(Long id) {
        Analysis a = analysisRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Analizė #" + id + " nerasta"));

        return AnalysisReport.builder()
                .make(a.getMake())
                .model(a.getModel())
                .year(a.getYear())
                .vin(a.getVin())
                .priceEstimate(a.getPriceEstimate())
                .priceCondition(a.getPriceCondition())
                .defects(a.getDefects())
                .recommendation(a.getRecommendation())
                .build();
    }
}
