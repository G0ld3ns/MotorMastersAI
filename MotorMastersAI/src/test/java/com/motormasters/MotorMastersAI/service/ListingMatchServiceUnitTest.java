package com.motormasters.MotorMastersAI.service;

import com.motormasters.MotorMastersAI.dto.CarSearchRequest;
import com.motormasters.MotorMastersAI.model.CarListing;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class ListingMatchServiceUnitTest {
    private final ListingMatchService service = new ListingMatchService();
    private CarSearchRequest request;

    @BeforeEach
    void setUp() {
        request = new CarSearchRequest();
        request.setMake("BMW");
        request.setModel("320");
        request.setYear(2020);
        request.setMileage(80000);
        request.setFuelType("diesel");
    }

    private CarListing listing(String title, Integer year, Integer mileage, String fuel) {
        return new CarListing(null, title, 10000, year, mileage, fuel, "a", "ss.lv");
    }

    static Stream<Arguments> matchingCases() {
        return Stream.of(
                Arguments.of("bmw 320d", 2020, 80000, "DIESEL", true),
                Arguments.of("Audi 320", 2020, 80000, "diesel", false),
                Arguments.of("BMW 330", 2020, 80000, "diesel", false),
                Arguments.of(null, 2020, 80000, "diesel", false),
                Arguments.of("BMW 320", 2018, 40000, "diesel", true),
                Arguments.of("BMW 320", 2022, 120000, "diesel", true),
                Arguments.of("BMW 320", 2017, 80000, "diesel", false),
                Arguments.of("BMW 320", 2023, 80000, "diesel", false),
                Arguments.of("BMW 320", null, 80000, "diesel", false),
                Arguments.of("BMW 320", 2020, 39999, "diesel", false),
                Arguments.of("BMW 320", 2020, 120001, "diesel", false),
                Arguments.of("BMW 320", 2020, null, "diesel", false),
                Arguments.of("BMW 320", 2020, 80000, "petrol", false),
                Arguments.of("BMW 320", 2020, 80000, null, false)
        );
    }

    @ParameterizedTest
    @MethodSource("matchingCases")
    void evaluatesEachCriterionAndBoundary(String title, Integer year, Integer mileage,
                                           String fuel, boolean matches) {
        CarListing listing = listing(title, year, mileage, fuel);
        assertEquals(matches ? List.of(listing) : List.of(),
                service.filterSimilar(List.of(listing), request));
    }

    @Test
    void omittedCriteriaDoNotExcludeListingsWithMissingValues() {
        CarListing missing = listing(null, null, null, null);
        assertEquals(List.of(missing), service.filterSimilar(List.of(missing), new CarSearchRequest()));
    }

    @Test
    void omittedMakeStillAppliesModelCriterion() {
        request.setMake(null);
        CarListing noTitle = listing(null, 2020, 80000, "diesel");
        CarListing matching = listing("Other 320", 2020, 80000, "diesel");
        assertEquals(List.of(matching), service.filterSimilar(List.of(noTitle, matching), request));
    }

    @Test
    void maintainsInputOrderAndReturnsOnlyMatchingListings() {
        CarListing first = listing("BMW 320d", 2020, 80000, "diesel");
        CarListing rejected = listing("BMW 330", 2020, 80000, "diesel");
        CarListing second = listing("BMW 320i", 2021, 70000, "diesel");
        assertEquals(List.of(first, second), service.filterSimilar(List.of(first, rejected, second), request));
    }

    @Test
    void emptyInputReturnsEmptyList() {
        assertTrue(service.filterSimilar(List.of(), request).isEmpty());
    }
}
