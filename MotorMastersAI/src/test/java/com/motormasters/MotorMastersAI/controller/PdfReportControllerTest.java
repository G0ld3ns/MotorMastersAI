package com.motormasters.MotorMastersAI.controller;

import com.motormasters.MotorMastersAI.pdf.AnalysisReport;
import com.motormasters.MotorMastersAI.pdf.AnalysisReportMapper;
import com.motormasters.MotorMastersAI.pdf.PdfReportController;
import com.motormasters.MotorMastersAI.pdf.PdfReportService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import java.util.List;
import static org.mockito.Mockito.when;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PdfReportController.class)
class PdfReportControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PdfReportService pdfReportService;

    @MockitoBean
    private AnalysisReportMapper analysisReportMapper;

    @Test
    void shouldReturnPdf() throws Exception {
        AnalysisReport report = AnalysisReport.builder()
                .make("BMW")
                .model("320d")
                .year(2019)
                .vin("WBA12345678901234")
                .priceEstimate("15000 EUR")
                .priceCondition("Good")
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
