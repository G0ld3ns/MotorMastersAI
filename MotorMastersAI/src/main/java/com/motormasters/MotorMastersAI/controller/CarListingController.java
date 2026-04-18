package com.motormasters.MotorMastersAI.controller;

import com.motormasters.MotorMastersAI.model.CarListing;
import com.motormasters.MotorMastersAI.repository.CarListingRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/car-listings")
public class CarListingController {

    private final CarListingRepository carListingRepository;

    public CarListingController(CarListingRepository carListingRepository) {
        this.carListingRepository = carListingRepository;
    }

    @PostMapping
    public CarListing addListing(@RequestBody CarListing listing) {
        return carListingRepository.save(listing);
    }

    @GetMapping
    public List<CarListing> getAllListings() {
        return carListingRepository.findAll();
    }
}
