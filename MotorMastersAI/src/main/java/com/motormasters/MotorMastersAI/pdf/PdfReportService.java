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

        doc.add(new Paragraph("MotorMasters AI — Analizes ataskaita")
                .setFontSize(20)
                .setBold()
                .setTextAlignment(TextAlignment.CENTER)
                .setMarginBottom(20));

        doc.add(new Paragraph("Automobilio duomenys / ivesti duomenys")
                .setFontSize(14)
                .setBold()
                .setMarginBottom(6));

        Table carTable = new Table(UnitValue.createPercentArray(new float[]{1, 2}))
                .useAllAvailableWidth();

        addRow(carTable, "Analizes ID", report.getRequestId());
        addRow(carTable, "Marke / Modelis", join(report.getMake(), report.getModel()));
        addRow(carTable, "Metai", report.getYear());
        addRow(carTable, "VIN", report.getVin());
        addRow(carTable, "Rida", formatMileage(report.getMileage()));
        addRow(carTable, "Kuro tipas", report.getFuelType());
        addRow(carTable, "Defektu aprasymas", report.getDescription());

        doc.add(carTable);

        doc.add(new Paragraph("Kainos analizes rezultatai")
                .setFontSize(14)
                .setBold()
                .setMarginTop(16)
                .setMarginBottom(6));

        Table priceTable = new Table(UnitValue.createPercentArray(new float[]{1, 2}))
                .useAllAvailableWidth();

        addRow(priceTable, "Vidutine kaina", formatPrice(report.getAveragePrice(), report.getCurrency()));
        addRow(priceTable, "Minimali kaina", formatPrice(report.getPriceRangeMin(), report.getCurrency()));
        addRow(priceTable, "Maksimali kaina", formatPrice(report.getPriceRangeMax(), report.getCurrency()));
        addRow(priceTable, "Vertinimo statusas", Boolean.TRUE.equals(report.getPreliminary()) ? "Preliminarus" : "Pakankamai duomenu");
        addRow(priceTable, "Pastaba", report.getPriceMessage());

        doc.add(priceTable);

        doc.add(new Paragraph("Defektai")
                .setFontSize(14)
                .setBold()
                .setMarginTop(16)
                .setMarginBottom(6));

        if (report.getDefects() == null || report.getDefects().isEmpty()) {
            doc.add(new Paragraph("Defektu nerasta arba jie dar neapskaiciuoti.")
                    .setFontColor(ColorConstants.DARK_GRAY));
        } else {
            List defectList = new List()
                    .setSymbolIndent(12)
                    .setListSymbol("• ");

            report.getDefects().forEach(defectList::add);

            doc.add(defectList);
        }

        Table impactTable = new Table(UnitValue.createPercentArray(new float[]{1, 2}))
                .useAllAvailableWidth()
                .setMarginTop(8);

        addRow(impactTable, "Bendras poveikis EUR", formatPrice(report.getTotalImpactEur(), report.getCurrency()));
        addRow(impactTable, "Bendras poveikis %", formatPercent(report.getTotalImpactPct()));

        doc.add(impactTable);

        doc.close();

        return out.toByteArray();
    }

    private void addRow(Table table, String label, Object value) {
        table.addCell(new Cell()
                .add(new Paragraph(label).setBold())
                .setBackgroundColor(ColorConstants.LIGHT_GRAY));

        table.addCell(new Cell()
                .add(new Paragraph(emptyToDash(value))));
    }

    private String join(String first, String second) {
        String combined = ((first == null ? "" : first) + " " + (second == null ? "" : second)).trim();
        return combined.isBlank() ? "—" : combined;
    }

    private String formatMileage(Integer mileage) {
        return mileage == null ? "—" : mileage + " km";
    }

    private String formatPrice(Number amount, String currency) {
        if (amount == null) return "—";
        return String.format("%,.0f %s", amount.doubleValue(), currency == null ? "EUR" : currency);
    }

    private String formatPercent(Double percent) {
        if (percent == null) return "—";
        return String.format("%.1f%%", percent);
    }

    private String emptyToDash(Object value) {
        if (value == null) return "—";

        String text = String.valueOf(value);

        return text.isBlank() ? "—" : text;
    }
}