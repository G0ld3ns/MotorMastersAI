package com.motormasters.MotorMastersAI.service;

import com.motormasters.MotorMastersAI.model.CarListing;
import com.motormasters.MotorMastersAI.provider.ListingProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
class ListingMatchServiceTest {

    private MockMvc mockMvc;

    @Autowired
    private WebApplicationContext webApplicationContext;

    @MockitoBean
    private ListingProvider listingProvider;

    @BeforeEach
    void setUp() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(this.webApplicationContext).build();
    }

    @Test
    @DisplayName("Should return only matching listings")
    void shouldReturnOnlyMatchingListings() throws Exception {

        when(listingProvider.search(any())).thenReturn(List.of(
                new CarListing(null, "BMW 320d xDrive", 22000, 2021, 90_000,
                        "diesel", "https://ss.lv/bmw-320d-1", "ss.lv"),

                new CarListing(null, "BMW 320i Sedan", 19000, 2019, 65_000,
                        "diesel", "https://ss.lv/bmw-320i-2", "ss.lv"),

                new CarListing(null, "Audi A4 2.0 TDI", 21000, 2020, 80_000,
                        "diesel", "https://ss.lv/audi-a4-3", "ss.lv"),

                new CarListing(null, "BMW 320d", 14000, 2015, 80_000,
                        "diesel", "https://ss.lv/bmw-old-4", "ss.lv"),

                new CarListing(null, "BMW 320d", 17000, 2020, 130_000,
                        "diesel", "https://ss.lv/bmw-highmile-5", "ss.lv")
        ));

        mockMvc.perform(post("/api/price-estimation")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "make": "BMW",
                                  "model": "320",
                                  "year": 2020,
                                  "mileage": 80000,
                                  "fuelType": "diesel"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.listings", hasSize(2)))
                .andExpect(jsonPath("$.listings[*].title", everyItem(notNullValue())))
                .andExpect(jsonPath("$.listings[*].price", everyItem(greaterThan(0))))
                .andExpect(jsonPath("$.listings[*].url", everyItem(notNullValue())))
                .andExpect(jsonPath("$.listings[*].source", everyItem(notNullValue())))
                .andExpect(jsonPath("$.listings[*].title",
                        not(hasItem(containsStringIgnoringCase("audi")))))
                .andExpect(jsonPath("$.estimatedPrice", greaterThan(0)))
                .andExpect(jsonPath("$.currency", is("EUR")));
    }

    @Test
    @DisplayName("Should remove duplicate URLs")
    void shouldRemoveDuplicateUrls() throws Exception {

        when(listingProvider.search(any())).thenReturn(List.of(
                new CarListing(null, "BMW 320d", 22000, 2020, 80_000,
                        "diesel", "https://ss.lv/bmw-320d-unique-1", "ss.lv"),

                new CarListing(null, "BMW 320d", 22000, 2020, 80_000,
                        "diesel", "https://ss.lv/bmw-320d-unique-1", "ss.lv"),

                new CarListing(null, "BMW 320i", 19000, 2021, 70_000,
                        "diesel", "https://ss.lv/bmw-320i-unique-2", "ss.lv"),

                new CarListing(null, "BMW 320i", 19000, 2021, 70_000,
                        "diesel", "https://ss.lv/bmw-320i-unique-2", "ss.lv"),

                new CarListing(null, "BMW 320d xDrive", 25000, 2022, 50_000,
                        "diesel", "https://ss.lv/bmw-xdrive-unique-3", "ss.lv"),

                new CarListing(null, "BMW 320d Manual", 18000, 2020, 85_000,
                        "diesel", null, "autoplius.lt")
        ));

        mockMvc.perform(post("/api/price-estimation")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "make": "BMW",
                                  "model": "320",
                                  "year": 2020,
                                  "fuelType": "diesel"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.listings", hasSize(4)))
                .andExpect(jsonPath(
                        "$.listings[?(@.url == 'https://ss.lv/bmw-320d-unique-1')]",
                        hasSize(1)))
                .andExpect(jsonPath(
                        "$.listings[?(@.url == 'https://ss.lv/bmw-320i-unique-2')]",
                        hasSize(1)))
                .andExpect(jsonPath(
                        "$.listings[?(@.url == 'https://ss.lv/bmw-xdrive-unique-3')]",
                        hasSize(1)))
                .andExpect(jsonPath(
                        "$.listings[?(@.source == 'autoplius.lt')]",
                        hasSize(1)))
                .andExpect(jsonPath("$.currency", is("EUR")));
    }
}