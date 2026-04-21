package com.motormasters.MotorMastersAI.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(name = "analysis_requests")
public class AnalysisRequest {

  @Id
  @Column(name = "request_id")
  private String requestId;

  @Column(name = "vin")
  private String vin;

  @Column(name = "make")
  private String make;

  @Column(name = "model")
  private String model;

  // Use a non-reserved column name in the DB to avoid H2 SQL syntax issues
  @Column(name = "vehicle_year")
  private Integer year;

  @Column(name = "mileage")
  private Integer mileage;

  @Column(name = "fuel_type")
  private String fuelType;

  @Column(name = "description", length = 5000)
  private String description;

  @Column(name = "average_price")
  private Integer averagePrice;

  @Column(name = "purchase_price")
  private Integer purchasePrice;

  @Column(name = "repair_costs")
  private Double repairCosts;

  @Column(name = "status")
  private String status;

  @Column(name = "created_at")
  private LocalDateTime createdAt;

  public AnalysisRequest() {
    this.requestId = UUID.randomUUID().toString();
    this.createdAt = LocalDateTime.now();
    this.status = "QUEUED";
  }

}
