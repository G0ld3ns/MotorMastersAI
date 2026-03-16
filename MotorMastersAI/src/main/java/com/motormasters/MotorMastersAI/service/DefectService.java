package com.motormasters.MotorMastersAI.service;

import com.motormasters.MotorMastersAI.dto.DefectImpactItem;
import com.motormasters.MotorMastersAI.dto.DefectImpactResponse;
import com.motormasters.MotorMastersAI.model.DefectResult;
import com.motormasters.MotorMastersAI.repository.DefectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DefectService {

    private final DefectRepository defectRepository;

    public void addDefect(DefectResult defect) {
        defectRepository.save(defect);
    }

    public DefectImpactResponse getDefectImpact(String requestId) {
        List<DefectResult> defects = defectRepository.findByRequestId(requestId);

        List<DefectImpactItem> items = defects.stream()
                .map(this::toImpactItem)
                .collect(Collectors.toList());

        double totalEur = defects.stream()
                .filter(d -> !d.getImpactUnknown())
                .mapToDouble(DefectResult::getPriceImpactEur)
                .sum();

        double totalPct = defects.stream()
                .filter(d -> !d.getImpactUnknown())
                .mapToDouble(DefectResult::getPriceImpactPct)
                .sum();

        return new DefectImpactResponse(items, totalEur, totalPct);
    }

    private DefectImpactItem toImpactItem(DefectResult d) {
        return new DefectImpactItem(
                d.getType(),
                d.getSeverity().name(),
                d.getImpactUnknown() ? null : d.getPriceImpactEur(),
                d.getImpactUnknown() ? null : d.getPriceImpactPct(),
                d.getImpactUnknown(),
                d.getSource().name()
        );
    }
}