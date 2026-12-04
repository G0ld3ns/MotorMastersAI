package com.motormasters.MotorMastersAI.service;

import com.motormasters.MotorMastersAI.dto.CarSearchRequest;
import com.motormasters.MotorMastersAI.dto.ComparableListingDto;
import com.motormasters.MotorMastersAI.dto.PriceEstimationResponse;
import com.motormasters.MotorMastersAI.model.CarListing;
import com.motormasters.MotorMastersAI.provider.ListingProvider;
import com.motormasters.MotorMastersAI.utils.PriceUtils;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.IntSummaryStatistics;
import java.util.List;
import java.util.Set;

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

        PriceStatistics prices = calculatePriceStatistics(matchedListings);
        int estimated = PriceUtils.roundToNearest10((int) prices.average());
        boolean preliminary = !missingFields.isEmpty() || matchedListings.size() < 3;
        String message = preliminary ? "Vertė preliminari" : null;
        List<ComparableListingDto> listings = matchedListings.stream()
                .map(this::toComparableListing)
                .toList();

        return PriceEstimationResponse.builder()
                .estimatedPrice(PriceUtils.nonNegative(estimated))
                .priceRangeMin(PriceUtils.nonNegative(prices.min()))
                .priceRangeMax(PriceUtils.nonNegative(prices.max()))
                .currency("EUR")
                .preliminary(preliminary)
                .message(message)
                .missingFields(missingFields)
                .listings(listings)
                .build();
    }
    private PriceStatistics calculatePriceStatistics(List<CarListing> listings) {
        IntSummaryStatistics statistics = listings.stream()
                .map(CarListing::getPrice)
                .filter(price -> price != null && price >= 0)
                .mapToInt(Integer::intValue)
                .summaryStatistics();
        if (statistics.getCount() == 0) {
            return new PriceStatistics(0, 0, 0);
        }
        return new PriceStatistics(statistics.getMin(), statistics.getMax(), statistics.getAverage());
    }

    private record PriceStatistics(int min, int max, double average) {}

    private ComparableListingDto toComparableListing(CarListing listing) {
        return new ComparableListingDto(
                listing.getTitle(),
                PriceUtils.nonNegative(listing.getPrice()),
                listing.getYear(),
                listing.getMileage(),
                listing.getFuelType(),
                listing.getUrl(),
                listing.getSource(),
                listing.getCreatedAt(),
                listing.getCreatedAt() == null ? null : listing.getCreatedAt().toLocalDate().toString(),
                false
        );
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
        Set<String> seenUrls = new HashSet<>();

        for (CarListing listing : listings) {
            String url = listing.getUrl();

            if (url == null || url.isBlank() || seenUrls.add(url)) {
                result.add(listing);
            }
        }

        return result;
    }
}
