package com.motormasters.MotorMastersAI.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class CarListing {

    public CarListing(Long id, String title, Integer price, Integer year, Integer mileage, String fuelType, String url, String source) {
        this.id = id;
        this.title = title;
        this.price = price;
        this.year = year;
        this.mileage = mileage;
        this.fuelType = fuelType;
        this.url = url;
        this.source = source;
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    private Integer price;
    private Integer year;
    private Integer mileage;
    private String fuelType;
    private String url;
    private String source;

    private LocalDateTime createdAt;
}