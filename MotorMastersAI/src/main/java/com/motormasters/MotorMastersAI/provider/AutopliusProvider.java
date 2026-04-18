package com.motormasters.MotorMastersAI.provider;

import com.motormasters.MotorMastersAI.dto.CarSearchRequest;
import com.motormasters.MotorMastersAI.model.CarListing;
import com.motormasters.MotorMastersAI.repository.CarListingRepository;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Primary
@Service
public class AutopliusProvider implements ListingProvider {

    private final CarListingRepository carListingRepository;

    public AutopliusProvider(CarListingRepository carListingRepository) {
        this.carListingRepository = carListingRepository;
    }

    @Override
    public List<CarListing> search(CarSearchRequest request) {
        List<CarListing> dbListings = new ArrayList<>(carListingRepository.findAll());

        if (!dbListings.isEmpty()) {
            return dbListings;
        }

        List<CarListing> fallback = new ArrayList<>();

        CarListing a = new CarListing();
        a.setTitle("BMW 320d 2010");
        a.setYear(2010);
        a.setMileage(118000);
        a.setFuelType("Diesel");
        a.setTransmission("Automatic");
        a.setPrice((int) 6200.0);
        a.setSource("hardcoded");
        fallback.add(a);

        CarListing b = new CarListing();
        b.setTitle("BMW 320d EfficientDynamics 2011");
        b.setYear(2011);
        b.setMileage(131000);
        b.setFuelType("Diesel");
        b.setTransmission("Manual");
        b.setPrice((int) 6750.0);
        b.setSource("hardcoded");
        fallback.add(b);

        CarListing c = new CarListing();
        c.setTitle("BMW 320d Touring 2010");
        c.setYear(2010);
        c.setMileage(125000);
        c.setFuelType("Diesel");
        c.setTransmission("Automatic");
        c.setPrice((int) 6400.0);
        c.setSource("hardcoded");
        fallback.add(c);

        return fallback;
    }
}