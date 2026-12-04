// src/main/java/com/motormasters/MotorMastersAI/analysis/Analysis.java
package com.motormasters.MotorMastersAI.analysis;

import jakarta.persistence.*;
import lombok.Data;
import java.util.List;

@Entity
@Data
@Table(name = "analyses")
public class Analysis {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String make;
    private String model;
    private int year;
    private String vin;
    private String priceEstimate;
    private String priceCondition;

    @ElementCollection
    private List<String> defects;

    private String recommendation;
}