package com.motormasters.MotorMastersAI.service;

import com.motormasters.MotorMastersAI.dto.ScenarioRequest;
import com.motormasters.MotorMastersAI.model.ScenarioResult;

import java.util.List;

/** Financial calculations for a scenario with all required inputs. */
final class ScenarioCalculator {

    private ScenarioCalculator() {
    }

    static void complete(ScenarioRequest request, ScenarioResult.ScenarioType type, ScenarioResult result) {
        double totalCost = calculateTotalCost(request, type, result);
        double profit = valueOrZero(request.getRevenue()) - totalCost;
        result.setProfit(Math.round(profit * 100.0) / 100.0);
        result.setRoi(calculateRoi(profit, totalCost));
        result.setStatus(ScenarioResult.ScenarioStatus.COMPLETE);
        result.setMissingComponents(List.of());
    }

    private static double calculateTotalCost(ScenarioRequest request, ScenarioResult.ScenarioType type,
                                             ScenarioResult result) {
        double totalCost = valueOrZero(request.getPurchasePrice());

        double repair = valueOrZero(request.getRepairCost());
        if (type != ScenarioResult.ScenarioType.SELL_AS_IS) {
            totalCost += repair;
            result.setRepairCost(repair);
        } else {
            result.setRepairCost(0.0);
        }

        double logistics = valueOrZero(request.getLogisticsCost());
        if (type == ScenarioResult.ScenarioType.EXPORT) {
            totalCost += logistics;
            result.setLogisticsCost(logistics);
        } else {
            result.setLogisticsCost(0.0);
        }
        return totalCost;
    }

    private static double calculateRoi(double profit, double totalCost) {
        if (totalCost > 0) {
            double rawRoi = (profit / totalCost) * 100.0;
            return Math.round(rawRoi * 10.0) / 10.0;
        }
        return 0.0;
    }

    private static double valueOrZero(Double value) {
        return value != null ? value : 0.0;
    }
}
