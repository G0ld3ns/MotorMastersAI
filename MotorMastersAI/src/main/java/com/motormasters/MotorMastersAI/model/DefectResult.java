package com.motormasters.MotorMastersAI.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "defect_results")
@Data
@NoArgsConstructor
public class DefectResult {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String defectId;

    private String requestId;
    private String type;

    @Enumerated(EnumType.STRING)
    private Severity severity;

    private Double confidence;

    @Enumerated(EnumType.STRING)
    private ImpactType impactType;

    private Double priceImpactEur;
    private Double priceImpactPct;
    private Boolean impactUnknown = false;

    @Enumerated(EnumType.STRING)
    private Source source;

    public enum Severity { LOW, MEDIUM, HIGH }
    public enum ImpactType { BODY, INTERIOR, CHASSIS, UNKNOWN }
    public enum Source { PHOTO, TEXT }
}