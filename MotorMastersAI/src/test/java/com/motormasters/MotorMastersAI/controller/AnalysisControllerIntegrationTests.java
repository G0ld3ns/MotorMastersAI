package com.motormasters.MotorMastersAI.controller;

// ...existing code...

import org.hamcrest.Matchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
public class AnalysisControllerIntegrationTests {

    private MockMvc mvc;

    @Autowired
    private WebApplicationContext wac;

    @BeforeEach
    void setup() {
        this.mvc = MockMvcBuilders.webAppContextSetup(this.wac).build();
    }

    @Test
    void ShouldSuccessfulyCreateAnalysisRequest() throws Exception {
        String json = "{\"vin\":\"1HGCM82633A004352\",\"year\":2020,\"mileage\":12345,\"make\":\"Honda\",\"model\":\"Accord\",\"purchasePrice\":15000}";

        mvc.perform(post("/analysis")
                        .contentType("application/json")
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.request_id").isNotEmpty());
    }

    @Test
    void ShouldFailDueToVinCodeValidationFail() throws Exception {
        String json = "{\"vin\":\"SHORTVIN\",\"year\":2020,\"mileage\":12345}";

        mvc.perform(post("/analysis")
                        .contentType("application/json")
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(Matchers.containsString("VIN must be 17 characters")));
    }
}
