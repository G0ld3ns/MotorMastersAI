package com.motormasters.MotorMastersAI.service;

import com.motormasters.MotorMastersAI.dto.CarSearchRequest;
import com.motormasters.MotorMastersAI.dto.ComparableListingDto;
import com.motormasters.MotorMastersAI.dto.PriceEstimationResponse;
import com.motormasters.MotorMastersAI.model.CarListing;
import com.motormasters.MotorMastersAI.provider.ListingProvider;
import com.motormasters.MotorMastersAI.utils.PriceUtils;
import org.springframework.stereotype.Service;
import java.util.ArrayList;

import java.util.List;

@Service
public class PriceEstimationService {

    private final ListingProvider listingProvider;
    private final ListingMatchService matcherService;

    public PriceEstimationService(ListingProvider listingProvider, ListingMatchService matcherService) {
        this.listingProvider = listingProvider;
        this.matcherService = matcherService;
    }

    public PriceEstimationResponse estimate(CarSearchRequest request) {
        List<String> missingFields = getMissingFields(request);
        List<CarListing> rawListings = listingProvider.search(request);
        List<CarListing> matchedListings = deduplicateByUrl(
                matcherService.filterSimilar(rawListings, request)
        );


        if (matchedListings.isEmpty()) {
            return PriceEstimationResponse.builder()
                    .estimatedPrice(0)
                    .priceRangeMin(0)
                    .priceRangeMax(0)
                    .currency("EUR")
                    .preliminary(true)
                    .message("Nėra pakankamai duomenų")
                    .missingFields(missingFields)
                    .listings(List.of())
                    .build();
        }

        int min = matchedListings.stream()
                .map(CarListing::getPrice)
                .filter(p -> p != null && p >= 0)
                .min(Integer::compareTo)
                .orElse(0);

        int max = matchedListings.stream()
                .map(CarListing::getPrice)
                .filter(p -> p != null && p >= 0)
                .max(Integer::compareTo)
                .orElse(0);

        double average = matchedListings.stream()
                .map(CarListing::getPrice)
                .filter(p -> p != null && p >= 0)
                .mapToInt(Integer::intValue)
                .average()
                .orElse(0);

        int estimated = PriceUtils.roundToNearest10((int) average);

        boolean preliminary = !missingFields.isEmpty() || matchedListings.size() < 3;

        String message = null;
        if (!missingFields.isEmpty() || matchedListings.size() < 3) {
            message = "Vertė preliminari";
        }

        List<ComparableListingDto> listings = matchedListings.stream()
                .map(l -> new ComparableListingDto(
                        l.getTitle(),
                        PriceUtils.nonNegative(l.getPrice()),
                        l.getYear(),
                        l.getMileage(),
                        l.getFuelType(),
                        l.getUrl(),
                        l.getSource(),
                        l.getCreatedAt(),
                        l.getCreatedAt() == null ? null : l.getCreatedAt().toLocalDate().toString(),
                        false
                ))
                .toList();

        return PriceEstimationResponse.builder()
                .estimatedPrice(PriceUtils.nonNegative(estimated))
                .priceRangeMin(PriceUtils.nonNegative(min))
                .priceRangeMax(PriceUtils.nonNegative(max))
                .currency("EUR")
                .preliminary(preliminary)
                .message(message)
                .missingFields(missingFields)
                .listings(listings)
                .build();
    }
    private List<String> getMissingFields(CarSearchRequest request) {
        List<String> missing = new ArrayList<>();

        if (request.getMake() == null || request.getMake().isBlank()) missing.add("make");
        if (request.getModel() == null || request.getModel().isBlank()) missing.add("model");
        if (request.getYear() == null) missing.add("year");
        if (request.getMileage() == null) missing.add("mileage");

        return missing;
    }

    private List<CarListing> deduplicateByUrl(List<CarListing> listings) {
        List<CarListing> result = new ArrayList<>();
        List<String> seenUrls = new ArrayList<>();

        for (CarListing listing : listings) {
            String url = listing.getUrl();

            if (url == null || url.isBlank()) {
                result.add(listing);
                continue;
            }

            if (!seenUrls.contains(url)) {
                seenUrls.add(url);
                result.add(listing);
            }
        }

        return result;
    }
}
