package com.motormasters.MotorMastersAI.service;

import com.motormasters.MotorMastersAI.dto.CarSearchRequest;
import com.motormasters.MotorMastersAI.model.CarListing;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ListingMatchService {

    public List<CarListing> filterSimilar(List<CarListing> listings, CarSearchRequest request) {
        List<CarListing> matched = listings.stream()
                .filter(l -> request.getMake() == null || l.getTitle().toLowerCase().contains(request.getMake().toLowerCase()))
                .filter(l -> {
                    if (request.getModel() == null) return true;
                    String model = request.getModel().toLowerCase().replaceAll("[a-z]+$", "").trim(); // "320d" -> "320"
                    return l.getTitle().toLowerCase().contains(model);
                })
                .filter(l -> request.getYear() == null || (l.getYear() != null && Math.abs(l.getYear() - request.getYear()) <= 2))
                .filter(l -> request.getMileage() == null || l.getMileage() == null || Math.abs(l.getMileage() - request.getMileage()) <= 40000)
                .filter(l -> request.getFuelType() == null || l.getFuelType() == null || l.getFuelType().equalsIgnoreCase(request.getFuelType()))
                .filter(l -> request.getTransmission() == null || (l.getTransmission() != null && l.getTransmission().equalsIgnoreCase(request.getTransmission())))
                .collect(Collectors.toList());

        return deduplicateByUrl(matched);
    }

    private List<CarListing> deduplicateByUrl(List<CarListing> listings) {
        Set<String> seenUrls = new HashSet<>();
        List<CarListing> result = new ArrayList<>();

        for (CarListing listing : listings) {
            String url = listing.getUrl();

            if (url == null || url.isBlank()) {
                result.add(listing);
                continue;
            }

            if (seenUrls.add(url)) {
                result.add(listing);
            }
        }

        return result;
    }
}
