package com.motormasters.MotorMastersAI.controllerTest;

import com.motormasters.MotorMastersAI.service.VinDecoderService;
import com.motormasters.MotorMastersAI.service.VinValidatorService;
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

import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
class VINvalidation {

    private MockMvc mockMvc;

    @Autowired
    private WebApplicationContext webApplicationContext;

    @MockitoBean
    private VinValidatorService vinValidatorService;

    @MockitoBean
    private VinDecoderService vinDecoderService;

    @BeforeEach
    void setUp() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(this.webApplicationContext).build();
    }

    @Test
    @DisplayName("Should return decoded VIN for valid input")
    void shouldReturnDecodedVinForValidInput() throws Exception {

        String vin = "WBA12345678901234";

        when(vinValidatorService.isValid(vin)).thenReturn(true);
        when(vinDecoderService.decodeManufacturer(vin)).thenReturn("BMW (Germany)");
        when(vinDecoderService.decodeYear(vin)).thenReturn(2007);

        mockMvc.perform(post("/api/vin/decode")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "vin": "WBA12345678901234"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.vin", is("WBA12345678901234")))
                .andExpect(jsonPath("$.valid", is(true)))
                .andExpect(jsonPath("$.manufacturer", is("BMW (Germany)")))
                .andExpect(jsonPath("$.year", is(2007)));
    }

    @Test
    @DisplayName("Should return bad request for invalid VIN")
    void shouldReturnBadRequestForInvalidVin() throws Exception {

        String vin = "WBA123";

        when(vinValidatorService.isValid(vin)).thenReturn(false);

        mockMvc.perform(post("/api/vin/decode")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "vin": "WBA123"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.vin", is("WBA123")))
                .andExpect(jsonPath("$.valid", is(false)))
                .andExpect(jsonPath("$.manufacturer", is("Unknown")))
                .andExpect(jsonPath("$.year", is(-1)));
    }
}