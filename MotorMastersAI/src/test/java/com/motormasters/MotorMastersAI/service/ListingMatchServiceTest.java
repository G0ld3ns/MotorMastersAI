package com.motormasters.MotorMastersAI.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.motormasters.MotorMastersAI.dto.CarSearchRequest;
import com.motormasters.MotorMastersAI.model.CarListing;
import com.motormasters.MotorMastersAI.provider.ListingProvider;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integraciniai testai – tikrina visą request kelią:
 *
 *   HTTP POST → PriceEstimationController
 *             → PriceEstimationService
 *             → ListingMatchService (filtravimas + deduplikavimas)
 *             → JSON atsakymas
 *
 * SsProvider pakeistas @MockBean, kad testai nepriklausytų nuo interneto,
 * tačiau visas kitas logikos flow yra tikras (ne mock'intas).
 */
@SpringBootTest
@AutoConfigureMockMvc
class ListingMatchServiceTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    // SsProvider scrape'ina ss.lv – testams keičiame į mock'ą,
    // kad kontroliuotume grąžinamus duomenis ir testai veiktų be interneto.
    @MockitoBean
    private ListingProvider listingProvider;

    // ============================================================
    // 1 TESTAS – filtravimas: ar grąžinami tik tinkami skelbimai
    // ============================================================

    /**
     * Scenarijus:
     *   Provider grąžina 5 skelbimus (mišriai tinkami/netinkami).
     *   Siunčiame POST /api/price-estimation su BMW 320 užklausa.
     *
     * Tikrinama per HTTP JSON atsakymą:
     *   – grąžinami TIK 2 tinkami skelbimai
     *   – kiekvienas turi: title, price, url
     *   – estimatedPrice yra teigiamas skaičius
     *   – currency = "EUR"
     */
    @Test
    @DisplayName("1 testas: POST /api/price-estimation grąžina tik atitinkančius skelbimus JSON formatu")
    void postPriceEstimation_returnsOnlyMatchingListingsAsJson() throws Exception {

        // --- PROVIDER DUOMENYS ---
        when(listingProvider.search(any())).thenReturn(List.of(

                // Tinka: BMW 320, 2021 m. (±2), 90k km (±40k), dyzelis, automatinė
                new CarListing("BMW 320d xDrive", 22000, 2021, 90_000,
                        "diesel", "automatic", "https://ss.lv/bmw-320d-1", "ss.lv"),

                // Tinka: BMW 320i, 2019 m. (±2), 65k km (±40k), dyzelis, automatinė
                new CarListing("BMW 320i Sedan", 19000, 2019, 65_000,
                        "diesel", "automatic", "https://ss.lv/bmw-320i-2", "ss.lv"),

                // NETINKA: kita markė
                new CarListing("Audi A4 2.0 TDI", 21000, 2020, 80_000,
                        "diesel", "automatic", "https://ss.lv/audi-a4-3", "ss.lv"),

                // NETINKA: metai per seni (2015, skiriasi >2)
                new CarListing("BMW 320d", 14000, 2015, 80_000,
                        "diesel", "automatic", "https://ss.lv/bmw-old-4", "ss.lv"),

                // NETINKA: rida per didelė (130k, skiriasi >40k)
                new CarListing("BMW 320d", 17000, 2020, 130_000,
                        "diesel", "automatic", "https://ss.lv/bmw-highmile-5", "ss.lv")
        ));

        // --- HTTP UŽKLAUSA ---
        CarSearchRequest request = new CarSearchRequest();
        request.setMake("BMW");
        request.setModel("320");
        request.setYear(2020);
        request.setMileage(80_000);
        request.setFuelType("diesel");
        request.setTransmission("automatic");

        // --- TIKRINIMAS ---
        mockMvc.perform(post("/api/price-estimation")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))

                // HTTP 200
                .andExpect(status().isOk())

                // Atsakymas yra JSON
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))

                // Grąžinti tik 2 tinkami skelbimai
                .andExpect(jsonPath("$.listings", hasSize(2)))

                // Kiekvienas skelbimas turi title
                .andExpect(jsonPath("$.listings[*].title", everyItem(notNullValue())))

                // Kiekvienas skelbimas turi teigiamą kainą
                .andExpect(jsonPath("$.listings[*].price", everyItem(greaterThan(0))))

                // Kiekvienas skelbimas turi URL
                .andExpect(jsonPath("$.listings[*].url", everyItem(notNullValue())))

                // Kiekvienas skelbimas turi source
                .andExpect(jsonPath("$.listings[*].source", everyItem(notNullValue())))

                // Netinkami skelbimai (Audi) nepateko į rezultatą
                .andExpect(jsonPath("$.listings[*].title",
                        not(hasItem(containsStringIgnoringCase("audi")))))

                // estimatedPrice yra skaičius > 0 (vidurkis iš 22000 ir 19000 = ~20500)
                .andExpect(jsonPath("$.estimatedPrice", greaterThan(0)))

                // Valiuta EUR
                .andExpect(jsonPath("$.currency", is("EUR")));
    }

    // ============================================================
    // 2 TESTAS – deduplikavimas: ar pašalinami pasikartojantys URL
    // ============================================================

    /**
     * Scenarijus:
     *   Provider grąžina 6 skelbimus: 2 unikalūs + 2 jų dublikatai (tas pats URL)
     *   + 1 unikalus + 1 be URL.
     *
     * Tikrinama per HTTP JSON atsakymą:
     *   – po deduplikavimo lieka tik 4 skelbimai
     *   – kiekvienas unikalus URL pasirodo tik 1 kartą
     *   – skelbimas be URL yra išlaikytas
     */
    @Test
    @DisplayName("2 testas: POST /api/price-estimation pašalina pasikartojančius URL (deduplikavimas)")
    void postPriceEstimation_removesDuplicateUrlsInJsonResponse() throws Exception {

        // --- PROVIDER DUOMENYS (hardcoded dublikatai) ---
        when(listingProvider.search(any())).thenReturn(List.of(

                // Unikalus #1
                new CarListing("BMW 320d", 22000, 2020, 80_000,
                        "diesel", "automatic", "https://ss.lv/bmw-320d-unique-1", "ss.lv"),

                // Dublikatas #1 – TAS PATS URL kaip #1
                new CarListing("BMW 320d", 22000, 2020, 80_000,
                        "diesel", "automatic", "https://ss.lv/bmw-320d-unique-1", "ss.lv"),

                // Unikalus #2
                new CarListing("BMW 320i", 19000, 2021, 70_000,
                        "diesel", "automatic", "https://ss.lv/bmw-320i-unique-2", "ss.lv"),

                // Dublikatas #2 – TAS PATS URL kaip #2
                new CarListing("BMW 320i", 19000, 2021, 70_000,
                        "diesel", "automatic", "https://ss.lv/bmw-320i-unique-2", "ss.lv"),

                // Unikalus #3
                new CarListing("BMW 320d xDrive", 25000, 2022, 50_000,
                        "diesel", "automatic", "https://ss.lv/bmw-xdrive-unique-3", "ss.lv"),

                // Be URL – turi būti išlaikytas
                new CarListing("BMW 320d Manual", 18000, 2020, 85_000,
                        "diesel", "automatic", null, "autoplius.lt")
        ));

        // --- HTTP UŽKLAUSA ---
        CarSearchRequest request = new CarSearchRequest();
        request.setMake("BMW");
        request.setModel("320");
        request.setYear(2020);
        request.setFuelType("diesel");
        request.setTransmission("automatic");

        // --- TIKRINIMAS ---
        mockMvc.perform(post("/api/price-estimation")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))

                // HTTP 200
                .andExpect(status().isOk())

                // Po deduplikavimo: 4 skelbimai (3 unikalūs + 1 be URL)
                .andExpect(jsonPath("$.listings", hasSize(4)))

                // Kiekvienas unikalus URL pasirodo tik 1 kartą
                .andExpect(jsonPath(
                        "$.listings[?(@.url == 'https://ss.lv/bmw-320d-unique-1')]",
                        hasSize(1)))

                .andExpect(jsonPath(
                        "$.listings[?(@.url == 'https://ss.lv/bmw-320i-unique-2')]",
                        hasSize(1)))

                .andExpect(jsonPath(
                        "$.listings[?(@.url == 'https://ss.lv/bmw-xdrive-unique-3')]",
                        hasSize(1)))

                // Skelbimas be URL turi būti rezultate (source = autoplius.lt)
                .andExpect(jsonPath(
                        "$.listings[?(@.source == 'autoplius.lt')]",
                        hasSize(1)))

                // Valiuta EUR
                .andExpect(jsonPath("$.currency", is("EUR")));
    }
}