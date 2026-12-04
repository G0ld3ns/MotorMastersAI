package com.motormasters.MotorMastersAI.service;

import com.motormasters.MotorMastersAI.dto.CarSearchRequest;
import com.motormasters.MotorMastersAI.model.CarListing;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Service
public class ListingMatchService {

    private static final int MAX_YEAR_DIFFERENCE = 2;
    private static final int MAX_MILEAGE_DIFFERENCE = 40000;

    public List<CarListing> filterSimilar(List<CarListing> listings, CarSearchRequest request) {
        return listings.stream()
                .filter(listing -> matchesTitle(listing, request.getMake()))
                .filter(listing -> matchesTitle(listing, request.getModel()))
                .filter(listing -> matchesYear(listing, request.getYear()))
                .filter(listing -> matchesMileage(listing, request.getMileage()))
                .filter(listing -> matchesFuelType(listing, request.getFuelType()))
                .collect(Collectors.toList());
    }

    private boolean matchesTitle(CarListing listing, String criterion) {
        return criterion == null || (listing.getTitle() != null
                && containsIgnoreCase(listing.getTitle(), criterion));
    }

    private boolean containsIgnoreCase(String title, String criterion) {
        return title.toLowerCase(Locale.getDefault()).contains(criterion.toLowerCase(Locale.getDefault()));
    }

    private boolean matchesYear(CarListing listing, Integer year) {
        return year == null || (listing.getYear() != null
                && Math.abs(listing.getYear() - year) <= MAX_YEAR_DIFFERENCE);
    }

    private boolean matchesMileage(CarListing listing, Integer mileage) {
        return mileage == null || (listing.getMileage() != null
                && Math.abs(listing.getMileage() - mileage) <= MAX_MILEAGE_DIFFERENCE);
    }

    private boolean matchesFuelType(CarListing listing, String fuelType) {
        return fuelType == null || (listing.getFuelType() != null
                && listing.getFuelType().equalsIgnoreCase(fuelType));
    }
}