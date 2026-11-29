package com.motormasters.MotorMastersAI.service;

import com.motormasters.MotorMastersAI.dto.CarSearchRequest;
import com.motormasters.MotorMastersAI.dto.ComparableListingDto;
import com.motormasters.MotorMastersAI.dto.PriceEstimationResponse;
import com.motormasters.MotorMastersAI.model.CarListing;
import com.motormasters.MotorMastersAI.provider.ListingProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PriceEstimationServiceUnitTest {
    private ListingProvider provider;
    private ListingMatchService matcher;
    private PriceEstimationService service;
    private CarSearchRequest request;

    @BeforeEach
    void setUp() {
        provider = mock(ListingProvider.class);
        matcher = mock(ListingMatchService.class);
        service = new PriceEstimationService(provider, matcher);
        request = new CarSearchRequest();
        request.setMake("BMW");
        request.setModel("320");
        request.setYear(2020);
        request.setMileage(80000);
        request.setFuelType("diesel");
    }

    private CarListing listing(String title, Integer price, String url) {
        return new CarListing(null, title, price, 2020, 80000, "diesel", url, "ss.lv");
    }

    private PriceEstimationResponse estimate(List<CarListing> matched) {
        List<CarListing> raw = List.of(listing("Raw listing", 500, "raw"));
        when(provider.search(request)).thenReturn(raw);
        when(matcher.filterSimilar(raw, request)).thenReturn(matched);
        PriceEstimationResponse response = service.estimate(request);
        verify(provider).search(request);
        verify(matcher).filterSimilar(raw, request);
        assertEquals("EUR", response.getCurrency());
        return response;
    }

    private void assertPrices(PriceEstimationResponse result, int min, int max, int estimated) {
        assertEquals(Integer.valueOf(min), result.getPriceRangeMin());
        assertEquals(Integer.valueOf(max), result.getPriceRangeMax());
        assertEquals(Integer.valueOf(estimated), result.getEstimatedPrice());
    }

    @Test
    void noMatchingListingsReturnsPreliminaryZeroEstimate() {
        PriceEstimationResponse result = estimate(List.of());
        assertPrices(result, 0, 0, 0);
        assertTrue(result.isPreliminary());
        assertEquals("Nėra pakankamai duomenų", result.getMessage());
        assertTrue(result.getListings().isEmpty());
        assertTrue(result.getMissingFields().isEmpty());
    }

    @Test
    void threeListingsReturnRoundedAverageAndMappedDetails() {
        CarListing first = listing("First", 1001, "a");
        first.setCreatedAt(LocalDateTime.of(2026, 1, 2, 12, 0));
        PriceEstimationResponse result = estimate(List.of(first, listing("Second", 2002, "b"),
                listing("Third", 3012, "c")));
        assertPrices(result, 1001, 3012, 2010);
        assertFalse(result.isPreliminary());
        assertNull(result.getMessage());
        assertTrue(result.getMissingFields().isEmpty());
        assertEquals(new ComparableListingDto("First", 1001, 2020, 80000, "diesel", "a", "ss.lv",
                first.getCreatedAt(), "2026-01-02", false), result.getListings().getFirst());
        assertNull(result.getListings().get(1).getLastUpdated());
    }

    @Test
    void fewerThanThreeListingsReturnsPreliminaryEstimate() {
        PriceEstimationResponse result = estimate(List.of(listing("Only", 1234, "a")));
        assertPrices(result, 1234, 1234, 1230);
        assertTrue(result.isPreliminary());
        assertEquals("Vertė preliminari", result.getMessage());
    }

    @Test
    void missingRequestFieldsMakeEstimatePreliminaryEvenWithThreeListings() {
        request.setMake(" ");
        request.setModel(null);
        request.setYear(null);
        request.setMileage(null);
        PriceEstimationResponse result = estimate(List.of(listing("A", 1000, "a"),
                listing("B", 2000, "b"), listing("C", 3000, "c")));
        assertPrices(result, 1000, 3000, 2000);
        assertTrue(result.isPreliminary());
        assertEquals("Vertė preliminari", result.getMessage());
        assertEquals(List.of("make", "model", "year", "mileage"), result.getMissingFields());
    }

    @Test
    void nullAndNegativePricesAreExcludedButZeroIsValid() {
        PriceEstimationResponse result = estimate(List.of(listing("Null", null, "a"),
                listing("Negative", -100, "b"), listing("Zero", 0, "c"), listing("Valid", 2000, "d")));
        assertPrices(result, 0, 2000, 1000);
        assertEquals(List.of(0, 0, 0, 2000), result.getListings().stream()
                .map(ComparableListingDto::getPrice).toList());
        assertFalse(result.isPreliminary());
    }

    @Test
    void allInvalidPricesReturnZeroStatisticsWithoutRemovingListings() {
        PriceEstimationResponse result = estimate(List.of(listing("Null", null, "a"),
                listing("Negative", -10, "b")));
        assertPrices(result, 0, 0, 0);
        assertEquals(2, result.getListings().size());
    }

    @Test
    void duplicateUrlsKeepFirstListingAndPreserveOrderIncludingMissingUrls() {
        PriceEstimationResponse result = estimate(List.of(
                listing("First", 1000, "a"), listing("Duplicate", 9999, "a"),
                listing("Null 1", 2000, null), listing("Blank 1", 3000, " "),
                listing("Second", 4000, "b"), listing("Null 2", 5000, null),
                listing("Blank 2", 6000, " ")));
        assertEquals(List.of("First", "Null 1", "Blank 1", "Second", "Null 2", "Blank 2"),
                result.getListings().stream().map(ComparableListingDto::getTitle).toList());
        assertPrices(result, 1000, 6000, 3500);
    }

    @Test
    void duplicateRemovalCanMakeEstimatePreliminary() {
        PriceEstimationResponse result = estimate(List.of(listing("First", 1000, "a"),
                listing("Duplicate", 9000, "a"), listing("Second", 3000, "b")));
        assertPrices(result, 1000, 3000, 2000);
        assertEquals(2, result.getListings().size());
        assertTrue(result.isPreliminary());
        assertEquals("Vertė preliminari", result.getMessage());
    }
}
