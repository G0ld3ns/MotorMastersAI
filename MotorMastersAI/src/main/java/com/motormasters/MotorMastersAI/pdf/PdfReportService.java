// src/main/java/com/motormasters/MotorMastersAI/pdf/PdfReportService.java
package com.motormasters.MotorMastersAI.pdf;

import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.List;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;

@Service
public class PdfReportService {

    public byte[] generate(AnalysisReport report) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        PdfWriter writer = new PdfWriter(out);
        PdfDocument pdf = new PdfDocument(writer);
        Document doc = new Document(pdf);

        // Antraštė
        doc.add(new Paragraph("MotorMasters AI — Analizės ataskaita")
                .setFontSize(20)
                .setBold()
                .setTextAlignment(TextAlignment.CENTER)
                .setMarginBottom(20));

        // Automobilio duomenys
        doc.add(new Paragraph("Automobilio duomenys").setFontSize(14).setBold().setMarginBottom(6));

        Table carTable = new Table(UnitValue.createPercentArray(new float[]{1, 2}))
                .useAllAvailableWidth();
        addRow(carTable, "Markė / Modelis", report.getMake() + " " + report.getModel());
        addRow(carTable, "Metai", String.valueOf(report.getYear()));
        addRow(carTable, "VIN", report.getVin() != null ? report.getVin() : "—");
        doc.add(carTable);

        // Kainos įvertis
        doc.add(new Paragraph("Kainos įvertis").setFontSize(14).setBold().setMarginTop(16).setMarginBottom(6));

        Table priceTable = new Table(UnitValue.createPercentArray(new float[]{1, 2}))
                .useAllAvailableWidth();
        addRow(priceTable, "Įvertinta vertė", report.getPriceEstimate());
        addRow(priceTable, "Vertinimas", report.getPriceCondition());
        doc.add(priceTable);

        // Defektai
        doc.add(new Paragraph("Nustatyti defektai").setFontSize(14).setBold().setMarginTop(16).setMarginBottom(6));

        if (report.getDefects() == null || report.getDefects().isEmpty()) {
            doc.add(new Paragraph("Defektų nerasta.").setFontColor(ColorConstants.DARK_GRAY));
        } else {
            List defectList = new List().setSymbolIndent(12).setListSymbol("• ");
            report.getDefects().forEach(d -> defectList.add(d));
            doc.add(defectList);
        }

        // Rekomendacija
        doc.add(new Paragraph("Rekomendacija").setFontSize(14).setBold().setMarginTop(16).setMarginBottom(6));
        doc.add(new Paragraph(report.getRecommendation()));

        doc.close();
        return out.toByteArray();
    }

    private void addRow(Table table, String label, String value) {
        table.addCell(new Cell().add(new Paragraph(label).setBold()).setBackgroundColor(ColorConstants.LIGHT_GRAY));
        table.addCell(new Cell().add(new Paragraph(value != null ? value : "—")));
    }
}