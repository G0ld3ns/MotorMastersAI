package com.motormasters.MotorMastersAI.controller;

import com.motormasters.MotorMastersAI.pdf.AnalysisReport;
import com.motormasters.MotorMastersAI.pdf.AnalysisReportMapper;
import com.motormasters.MotorMastersAI.pdf.PdfReportService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
class PdfReportControllerTest {

    private MockMvc mockMvc;

    @Autowired
    private WebApplicationContext webApplicationContext;

    @MockitoBean
    private PdfReportService pdfReportService;

    @MockitoBean
    private AnalysisReportMapper analysisReportMapper;

    @BeforeEach
    void setUp() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(this.webApplicationContext).build();
    }

    @Test
    @DisplayName("Should return PDF report")
    void shouldReturnPdf() throws Exception {

        AnalysisReport report = AnalysisReport.builder()
                .make("BMW")
                .model("320d")
                .year(2019)
                .vin("WBA12345678901234")
                .averagePrice(15000)
                .defects(List.of("Scratch on door"))
                .recommendation("Worth buying")
                .build();

        byte[] fakePdf = "fake pdf content".getBytes();

        when(analysisReportMapper.findById(1L)).thenReturn(report);
        when(pdfReportService.generate(report)).thenReturn(fakePdf);

        mockMvc.perform(get("/api/analyses/1/pdf"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", "application/pdf"))
                .andExpect(header().string("Content-Disposition", containsString("ataskaita-1.pdf")))
                .andExpect(content().bytes(fakePdf));
    }
}