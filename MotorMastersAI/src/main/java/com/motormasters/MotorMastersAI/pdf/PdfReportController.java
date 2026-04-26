package com.motormasters.MotorMastersAI.pdf;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class PdfReportController {

    private final PdfReportService pdfReportService;
    private final AnalysisReportMapper analysisReportMapper;

    @GetMapping("/analysis/{requestId}/pdf")
    public ResponseEntity<byte[]> downloadPdfByRequestId(@PathVariable String requestId) {
        AnalysisReport report = analysisReportMapper.findByRequestId(requestId);
        return buildPdfResponse(report, "ataskaita-" + requestId + ".pdf");
    }

    @GetMapping("/api/analyses/{id}/pdf")
    public ResponseEntity<byte[]> downloadLegacyPdf(@PathVariable Long id) {
        AnalysisReport report = analysisReportMapper.findById(id);
        return buildPdfResponse(report, "ataskaita-" + id + ".pdf");
    }

    private ResponseEntity<byte[]> buildPdfResponse(AnalysisReport report, String filename) {
        byte[] pdf = pdfReportService.generate(report);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(ContentDisposition.attachment()
                .filename(filename)
                .build());
        headers.setContentLength(pdf.length);

        return ResponseEntity.ok()
                .headers(headers)
                .body(pdf);
    }
}