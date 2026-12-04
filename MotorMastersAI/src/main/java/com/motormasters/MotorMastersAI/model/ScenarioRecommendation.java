package com.motormasters.MotorMastersAI.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "scenario_recommendations")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ScenarioRecommendation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String requestId;

    @Enumerated(EnumType.STRING)
    private RecommendationType recommendationType;

    @Column(columnDefinition = "TEXT")
    private String content; // AI sugeneruoti argumentai

    private String calculationVersion = "AI-v1.0";

    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() { this.createdAt = LocalDateTime.now(); }

    public enum RecommendationType { SELL_AS_IS, REPAIR_THEN_SELL, EXPORT, NEED_MORE_DATA }
}