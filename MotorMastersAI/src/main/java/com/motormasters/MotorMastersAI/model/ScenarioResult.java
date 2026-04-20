package com.motormasters.MotorMastersAI.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Entity
@Table(name = "scenario_results")
@Data
@NoArgsConstructor
public class ScenarioResult {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // Unikalus įrašo ID (reikalingas trynimui)

    private String requestId; // Susiejimas su konkrečia analize

    @Enumerated(EnumType.STRING)
    private ScenarioType scenarioType;

    private Double revenue;
    private Double purchasePrice;
    private Double repairCost;
    private Double logisticsCost;
    private Double profit;
    private Double roi;
    private Double confidence;

    @Enumerated(EnumType.STRING)
    private ScenarioStatus status;

    @ElementCollection
    private List<String> missingComponents;

    public enum ScenarioType { SELL_AS_IS, REPAIR_THEN_SELL, EXPORT }
    public enum ScenarioStatus { COMPLETE, INCOMPLETE }
}