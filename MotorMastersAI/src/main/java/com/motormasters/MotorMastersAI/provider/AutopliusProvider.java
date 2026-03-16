package com.motormasters.MotorMastersAI.provider;


import com.motormasters.MotorMastersAI.dto.CarSearchRequest;
import com.motormasters.MotorMastersAI.model.CarListing;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import java.util.List;

//kol kas naudojami pavyzdiniai duomenys
@Primary
@Service
public class AutopliusProvider implements ListingProvider {

    @Override
    public List<CarListing> search(CarSearchRequest request) {
        return List.of(
                new CarListing("BMW 320d 2018", 11900, 2018, 176000, "Diesel", "Automatic", "https://example.com/1", "Hardcoded"),
                new CarListing("BMW 320d 2017", 11200, 2017, 189000, "Diesel", "Automatic", "https://example.com/2", "Hardcoded"),
                new CarListing("BMW 320d 2019", 12900, 2019, 165000, "Diesel", "Automatic", "https://example.com/3", "Hardcoded"),
                new CarListing("BMW 318d 2018", 10500, 2018, 210000, "Diesel", "Manual", "https://example.com/4", "Hardcoded")
        );
    }
}
