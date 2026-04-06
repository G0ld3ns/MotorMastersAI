package com.motormasters.MotorMastersAI.controllerTest;

import com.motormasters.MotorMastersAI.controller.VinController;
import com.motormasters.MotorMastersAI.service.VinDecoderService;
import com.motormasters.MotorMastersAI.service.VinValidatorService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(VinController.class)

class VINvalidation {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private VinValidatorService vinValidatorService;

    @MockitoBean
    private VinDecoderService vinDecoderService;

    @Test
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
                .andExpect(jsonPath("$.vin").value("WBA12345678901234"))
                .andExpect(jsonPath("$.valid").value(true))
                .andExpect(jsonPath("$.manufacturer").value("BMW (Germany)"))
                .andExpect(jsonPath("$.year").value(2007));
    }

    @Test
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
                .andExpect(jsonPath("$.vin").value("WBA123"))
                .andExpect(jsonPath("$.valid").value(false))
                .andExpect(jsonPath("$.manufacturer").value("Unknown"))
                .andExpect(jsonPath("$.year").value(-1));
    }
}