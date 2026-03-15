package com.motormasters.MotorMastersAI.service;

import com.motormasters.MotorMastersAI.dto.DefectImpactItem;
import com.motormasters.MotorMastersAI.dto.DefectImpactResponse;
import com.motormasters.MotorMastersAI.model.DefectResult;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class DefectService {

    // Saugom atmintyje - ne DB, ne hardcode
    private final List<DefectResult> defectStorage = new ArrayList<>();

    public void addDefect(DefectResult defect) {
        defectStorage.add(defect);
    }

    public DefectImpactResponse getDefectImpact(String requestId) {
        List<DefectResult> defects = defectStorage.stream()
                .filter(d -> requestId.equals(d.getRequestId()))
                .collect(Collectors.toList());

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