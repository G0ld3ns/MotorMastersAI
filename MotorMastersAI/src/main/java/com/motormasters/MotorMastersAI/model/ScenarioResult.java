package com.motormasters.MotorMastersAI.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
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
    @Column(unique = true, nullable = false, updatable = false)
    private String calculationId;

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

    @Column(name = "created_at", nullable = true, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        // Sugeneruojame unikalų ID, pvz: CALC-1714123456
        if (this.calculationId == null) {
            this.calculationId = "CALC-" + System.currentTimeMillis();
        }
    }

    public enum ScenarioType { SELL_AS_IS, REPAIR_THEN_SELL, EXPORT }
    public enum ScenarioStatus { COMPLETE, INCOMPLETE }
}