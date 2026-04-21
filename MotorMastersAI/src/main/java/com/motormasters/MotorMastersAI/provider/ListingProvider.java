package com.motormasters.MotorMastersAI.provider;

import com.motormasters.MotorMastersAI.dto.CarSearchRequest;
import com.motormasters.MotorMastersAI.model.CarListing;

import java.util.List;

public interface ListingProvider {
    List<CarListing> search(CarSearchRequest request);
}
