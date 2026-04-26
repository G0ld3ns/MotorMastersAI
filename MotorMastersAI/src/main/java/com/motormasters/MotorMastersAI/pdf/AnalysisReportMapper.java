package com.motormasters.MotorMastersAI.pdf;

import com.motormasters.MotorMastersAI.analysis.Analysis;
import com.motormasters.MotorMastersAI.analysis.AnalysisRepository;
import com.motormasters.MotorMastersAI.dto.CarSearchRequest;
import com.motormasters.MotorMastersAI.dto.DefectImpactItem;
import com.motormasters.MotorMastersAI.dto.DefectImpactResponse;
import com.motormasters.MotorMastersAI.dto.PriceEstimationResponse;
import com.motormasters.MotorMastersAI.entity.AnalysisRequest;
import com.motormasters.MotorMastersAI.repository.AnalysisRequestRepository;
import com.motormasters.MotorMastersAI.service.DefectService;
import com.motormasters.MotorMastersAI.service.PriceEstimationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Component
@RequiredArgsConstructor
public class AnalysisReportMapper {

    private final AnalysisRepository analysisRepository;
    private final AnalysisRequestRepository analysisRequestRepository;
    private final PriceEstimationService priceEstimationService;
    private final DefectService defectService;

    public AnalysisReport findByRequestId(String requestId) {
        AnalysisRequest request = analysisRequestRepository.findByRequestId(requestId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Analizė " + requestId + " nerasta"));

        PriceEstimationResponse price = priceEstimationService.estimate(toCarSearchRequest(request));
        DefectImpactResponse defects = defectService.getDefectImpact(requestId);

        return AnalysisReport.builder()
                .requestId(request.getRequestId())
                .make(request.getMake())
                .model(request.getModel())
                .year(request.getYear())
                .vin(request.getVin())
                .mileage(request.getMileage())
                .fuelType(request.getFuelType())
                .description(request.getDescription())
                .averagePrice(price.getEstimatedPrice())
                .priceRangeMin(price.getPriceRangeMin())
                .priceRangeMax(price.getPriceRangeMax())
                .currency(price.getCurrency())
                .preliminary(price.isPreliminary())
                .priceMessage(price.getMessage())
                .defects(toDefectLines(defects.getDefects()))
                .totalImpactEur(defects.getTotalImpactEur())
                .totalImpactPct(defects.getTotalImpactPct())
                .recommendation(buildRecommendation(price, defects))
                .build();
    }

    public AnalysisReport findById(Long id) {
        Analysis a = analysisRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Analizė #" + id + " nerasta"));

        return AnalysisReport.builder()
                .requestId(String.valueOf(id))
                .make(a.getMake())
                .model(a.getModel())
                .year(a.getYear())
                .vin(a.getVin())
                .averagePrice(parseInteger(a.getPriceEstimate()))
                .priceMessage(a.getPriceCondition())
                .defects(a.getDefects())
                .recommendation(a.getRecommendation())
                .build();
    }

    private CarSearchRequest toCarSearchRequest(AnalysisRequest request) {
        CarSearchRequest carSearchRequest = new CarSearchRequest();
        carSearchRequest.setMake(request.getMake());
        carSearchRequest.setModel(request.getModel());
        carSearchRequest.setYear(request.getYear());
        carSearchRequest.setMileage(request.getMileage());
        carSearchRequest.setFuelType(request.getFuelType());
        return carSearchRequest;
    }

    private List<String> toDefectLines(List<DefectImpactItem> defects) {
        return defects.stream()
                .map(d -> {
                    String impact = d.getImpactUnknown()
                            ? "poveikis nežinomas"
                            : String.format("%.0f EUR / %.1f%%",
                            valueOrZero(d.getPriceImpactEur()),
                            valueOrZero(d.getPriceImpactPct()));

                    return d.getType() + " — " + d.getSeverity() + " (" + impact + ")";
                })
                .toList();
    }

    private String buildRecommendation(PriceEstimationResponse price, DefectImpactResponse defects) {
        if (price.getEstimatedPrice() == 0) {
            return "Kainos rekomendacija negalima, nes rasta per mažai palyginamų skelbimų.";
        }

        if (defects.getTotalImpactEur() > 0) {
            return "Įvertinkite defektų remonto kaštus prieš priimdami pirkimo sprendimą.";
        }

        return "Pagal pateiktus duomenis reikšmingų defektų poveikio kainai nenustatyta.";
    }

    private double valueOrZero(Double value) {
        return value == null ? 0.0 : value;
    }

    private Integer parseInteger(String value) {
        if (value == null) return null;

        String digits = value.replaceAll("[^0-9]", "");

        if (digits.isBlank()) return null;

        try {
            return Integer.parseInt(digits);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}