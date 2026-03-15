package com.motormasters.MotorMastersAI.service;

import com.motormasters.MotorMastersAI.dto.CarSearchRequest;
import com.motormasters.MotorMastersAI.dto.ComparableListingDto;
import com.motormasters.MotorMastersAI.dto.PriceEstimationResponse;
import com.motormasters.MotorMastersAI.model.CarListing;
import com.motormasters.MotorMastersAI.provider.ListingProvider;
import com.motormasters.MotorMastersAI.utils.PriceUtils;
import org.springframework.stereotype.Service;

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
        List<CarListing> rawListings = listingProvider.search(request);
        List<CarListing> matchedListings = matcherService.filterSimilar(rawListings, request);

        if (matchedListings.isEmpty()) {
            return PriceEstimationResponse.builder()
                    .estimatedPrice(0)
                    .priceRangeMin(0)
                    .priceRangeMax(0)
                    .currency("EUR")
                    .preliminary(true)
                    .message("Nėra pakankamai duomenų")
                    .missingFields(List.of())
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

        List<ComparableListingDto> listings = matchedListings.stream()
                .map(l -> new ComparableListingDto(
                        l.getTitle(),
                        PriceUtils.nonNegative(l.getPrice()),
                        l.getYear(),
                        l.getMileage(),
                        l.getFuelType(),
                        l.getUrl(),
                        l.getSource()
                ))
                .toList();

        return PriceEstimationResponse.builder()
                .estimatedPrice(PriceUtils.nonNegative(estimated))
                .priceRangeMin(PriceUtils.nonNegative(min))
                .priceRangeMax(PriceUtils.nonNegative(max))
                .currency("EUR")
                .preliminary(false)
                .message(null)
                .missingFields(List.of())
                .listings(listings)
                .build();
    }
}
