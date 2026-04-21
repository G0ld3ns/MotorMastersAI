package com.motormasters.MotorMastersAI.dto;


import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AnalysisRequestDTO {
  @Size(min = 17, max = 17, message = "VIN must be 17 characters")
  private String vin;

  @NotNull(message = "Year is required")
  private Integer year;

  @NotNull(message = "Mileage is required")
  @Min(value = 0, message = "Mileage must be positive")
  private Integer mileage;

  private String description;

  private String make;
  private String model;
  private String fuelType;

//  @NotNull(message = "Purchase price is required")
  @Min(value = 0, message = "Purchase price must be positive")
  private Integer purchasePrice;
}

