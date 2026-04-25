package com.motormasters.MotorMastersAI.provider;

import com.motormasters.MotorMastersAI.dto.CarSearchRequest;
import com.motormasters.MotorMastersAI.model.CarListing;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.context.annotation.Primary;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import java.util.ArrayList;
import java.util.List;

@Primary
@Service
public class SsProvider implements ListingProvider {

    private final RestTemplate restTemplate = new RestTemplate();

    private static final int DEFAULT_MAX_LISTING_AGE_DAYS = 14;

    private static final DateTimeFormatter SS_DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    @Override
    public List<CarListing> search(CarSearchRequest request) {
        List<CarListing> results = new ArrayList<>();
        try {
            String url = buildUrl(request);
            System.out.println("Fetching ss.lv: " + url);

            HttpHeaders headers = new HttpHeaders();
            headers.set("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36");
            headers.set("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8");
            headers.set("Accept-Language", "en-US,en;q=0.9,lv;q=0.8");

            HttpEntity<String> entity = new HttpEntity<>(headers);
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);

            String html = response.getBody();
            if (html == null || html.isBlank()) return results;

            System.out.println("HTML LENGTH: " + html.length());
            results = parseListings(html, url);
            System.out.println("Parsed " + results.size() + " listings from ss.lv");
        } catch (Exception e) {
            System.err.println("ss.lv error: " + e.getMessage());
        }
        List<CarListing> yearFiltered = results.stream()
                .filter(l -> request.getYear() == null || l.getYear() == null ||
                        Math.abs(l.getYear() - request.getYear()) <= 2)
                .collect(java.util.stream.Collectors.toList());

        System.out.println("Year-filtered: " + yearFiltered.size() + " listings, fetching details...");

        for (CarListing listing : yearFiltered) {
            enrichFromDetailPage(listing);
            try { Thread.sleep(300); } catch (InterruptedException ignored) {}
        }

        int maxAgeDays = request.getMaxListingAgeDays() == null
                ? DEFAULT_MAX_LISTING_AGE_DAYS
                : request.getMaxListingAgeDays();

        LocalDateTime minCreatedAt = LocalDateTime.now().minusDays(maxAgeDays);

        List<CarListing> freshListings = yearFiltered.stream()
                .filter(l -> l.getCreatedAt() != null)
                .filter(l -> !l.getCreatedAt().isBefore(minCreatedAt))
                .collect(java.util.stream.Collectors.toList());

        System.out.println("Fresh listings: " + freshListings.size()
                + " listings from last " + maxAgeDays + " days");

        return freshListings;
    }

    private String buildUrl(CarSearchRequest request) {
        String make = getMakeSlug(request.getMake());
        String model = getModelSlug(request.getMake(), request.getModel());
        return "https://www.ss.lv/lv/transport/cars/" + make + "/" + model + "/";
    }

    private List<CarListing> parseListings(String html, String baseUrl) {
        List<CarListing> listings = new ArrayList<>();
        Document doc = Jsoup.parse(html);

        // ss.lv rows have id starting with "tr_"
        Elements rows = doc.select("tr[id^=tr_]");
        System.out.println("Found " + rows.size() + " rows");

        for (Element row : rows) {
            try {
                CarListing listing = parseRow(row, baseUrl);
                if (listing != null) listings.add(listing);
            } catch (Exception e) {
                System.err.println("Row parse error: " + e.getMessage());
            }
        }
        return listings;
    }

    private CarListing parseRow(Element row, String baseUrl) {
        Element titleLink = row.selectFirst("td.msg2 a[href^=/msg/]");
        if (titleLink == null) {
            titleLink = row.selectFirst("a[href^=/msg/]");
        }
        if (titleLink == null) {
            System.out.println("Skipping row: no listing link found");
            return null;
        }

        String description = titleLink.text().trim();
        if (description.isBlank()) {
            description = row.text().trim();
        }

        String href = titleLink.attr("href");
        if (href == null || href.isBlank()) {
            System.out.println("Skipping row: href is blank");
            return null;
        }

        String url = href.startsWith("http") ? href : "https://www.ss.lv" + href;

        if (!url.contains("/msg/")) {
            System.out.println("Skipping row: not a valid listing URL -> " + url);
            return null;
        }

        String title = extractTitleFromUrl(href, description);

        String rowText = row.text();
        Integer year = extractYear(rowText);
        Integer mileage = extractMileage(rowText);
        String fuelType = extractFuelType(rowText);
        Integer price = extractPrice(row);

        System.out.println("Parsed listing URL: " + url);

        return new CarListing(null, title, price, year, mileage, fuelType, url, "ss.lv");
    }

    private String extractTitleFromUrl(String href, String fallback) {
        // href: /msg/lv/transport/cars/bmw/320/bhmoph.html
        Matcher m = Pattern.compile("/cars/([^/]+)/([^/]+)/").matcher(href);
        if (m.find()) {
            return m.group(1).toUpperCase() + " " + m.group(2).toUpperCase();
        }
        return fallback;
    }

    private Integer extractYear(String text) {
        Matcher m = Pattern.compile("\\b(19|20)\\d{2}\\b").matcher(text);
        return m.find() ? Integer.parseInt(m.group()) : null;
    }

    private Integer extractMileage(String text) {
        Matcher m = Pattern.compile("(\\d[\\d\\s]*?)\\s*(?:km|tūkst\\.?\\s*km)", Pattern.CASE_INSENSITIVE).matcher(text);
        if (m.find()) {
            try {
                String digits = m.group(1).replaceAll("\\s", "");
                int km = Integer.parseInt(digits);
                if (km < 1000) km = km * 1000;
                return km;
            } catch (NumberFormatException ignored) {}
        }
        return null;
    }

    private String extractFuelType(String text) {
        String s = text.toLowerCase();
        if (s.contains("dīzelis") || s.contains("diesel")) return "Diesel";
        if (s.contains("benzīns") || s.contains("petrol") || s.contains("бензин")) return "Petrol";
        if (s.contains("elektro") || s.contains("electric")) return "Electric";
        if (s.contains("hibrīds") || s.contains("hybrid")) return "Hybrid";
        if (s.contains("gāze") || s.contains("gas")) return "Gas";
        return null;
    }

    private Integer extractPrice(Element row) {
        // Price is in a td with class "msga2o" or contains € symbol
        Element priceCell = row.selectFirst("td.msga2o, td[class*=price]");
        if (priceCell != null) {
            String digits = priceCell.text().replaceAll("[^0-9]", "");
            if (!digits.isBlank()) {
                try { return Integer.parseInt(digits); } catch (NumberFormatException ignored) {}
            }
        }
        // Fallback: find € in any cell
        for (Element cell : row.select("td")) {
            if (cell.text().contains("€")) {
                String digits = cell.text().replaceAll("[^0-9]", "");
                if (!digits.isBlank()) {
                    try { return Integer.parseInt(digits); } catch (NumberFormatException ignored) {}
                }
            }
        }
        return null;
    }

    private String getMakeSlug(String make) {
        if (make == null) return "all";
        return switch (make.toLowerCase()) {
            case "bmw"                       -> "bmw";
            case "audi"                      -> "audi";
            case "volkswagen", "vw"          -> "volkswagen";
            case "mercedes", "mercedes-benz" -> "mercedes";
            case "toyota"                    -> "toyota";
            case "ford"                      -> "ford";
            case "opel"                      -> "opel";
            case "skoda"                     -> "skoda";
            case "volvo"                     -> "volvo";
            case "honda"                     -> "honda";
            case "hyundai"                   -> "hyundai";
            case "kia"                       -> "kia";
            case "nissan"                    -> "nissan";
            case "mazda"                     -> "mazda";
            case "renault"                   -> "renault";
            case "peugeot"                   -> "peugeot";
            default                          -> make.toLowerCase();
        };
    }

    private String getModelSlug(String make, String model) {
        if (model == null) return "all";
        if (make == null) return model.toLowerCase();
        return switch (make.toLowerCase() + ":" + model.toLowerCase()) {
            case "bmw:320", "bmw:320d", "bmw:320i" -> "320";
            case "bmw:318", "bmw:318d"              -> "318";
            case "bmw:330", "bmw:330d"              -> "330";
            case "bmw:3", "bmw:3 series"            -> "3-series";
            case "bmw:520", "bmw:520d"              -> "520";
            case "bmw:5", "bmw:5 series"            -> "5-series";
            case "bmw:x5"                           -> "x5";
            case "bmw:x3"                           -> "x3";
            case "audi:a4"                          -> "a4";
            case "audi:a6"                          -> "a6";
            case "audi:a3"                          -> "a3";
            case "volkswagen:golf", "vw:golf"       -> "golf";
            case "volkswagen:passat", "vw:passat"   -> "passat";
            default                                 -> model.toLowerCase();
        };
    }

    private void enrichFromDetailPage(CarListing listing) {

        if (listing == null || listing.getUrl() == null || listing.getUrl().isBlank()) {
            System.out.println("Skipping detail fetch: missing URL");
            return;
        }

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.set("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36");
            HttpEntity<String> entity = new HttpEntity<>(headers);

            ResponseEntity<String> response = restTemplate.exchange(
                    listing.getUrl(), HttpMethod.GET, entity, String.class);

            String html = response.getBody();
            if (html == null) return;

            Document doc = Jsoup.parse(html);

            listing.setCreatedAt(extractCreatedAt(doc));
            System.out.println("Listing date: " + listing.getCreatedAt());

            Element fuelEl = doc.getElementById("tdo_15");
            if (fuelEl != null && listing.getFuelType() == null) {
                String fuelText = fuelEl.text().trim().toLowerCase();
                if (fuelText.contains("dīzelis") || fuelText.contains("diesel")) listing.setFuelType("Diesel");
                else if (fuelText.contains("benzīns") || fuelText.contains("petrol")) listing.setFuelType("Petrol");
                else if (fuelText.contains("elektro")) listing.setFuelType("Electric");
                else if (fuelText.contains("hibrīds") || fuelText.contains("hybrid")) listing.setFuelType("Hybrid");
                else if (fuelText.contains("gāze")) listing.setFuelType("Gas");
            }

            Element kmEl = doc.getElementById("tdo_16");
            if (kmEl != null && listing.getMileage() == null) {
                String kmText = kmEl.text().replaceAll("[^0-9]", "");
                if (!kmText.isBlank()) {
                    int km = Integer.parseInt(kmText);
                    if (km < 1000) km = km * 1000;
                    listing.setMileage(km);
                }
            }

        } catch (Exception e) {
            System.err.println("Detail page error for " + listing.getUrl() + ": " + e.getMessage());
        }
    }

    private LocalDateTime extractCreatedAt(Document doc) {
        for (Element element : doc.select(".msg_footer")) {
            String text = element.text();

            Matcher matcher = Pattern
                    .compile("Datums:?\\s*(\\d{2}\\.\\d{2}\\.\\d{4}\\s+\\d{2}:\\d{2})")
                    .matcher(text);

            if (matcher.find()) {
                try {
                    return LocalDateTime.parse(matcher.group(1), SS_DATE_FORMAT);
                } catch (DateTimeParseException e) {
                    System.err.println("Could not parse listing date: " + matcher.group(1));
                    return null;
                }
            }
        }

        System.out.println("Could not find Datums field in listing detail page");
        return null;
    }

    private String getFuelParam(String fuel) {
        if (fuel == null) return null;
        return switch (fuel.toLowerCase()) {
            case "diesel"   -> "d";
            case "petrol"   -> "b";
            case "electric" -> "e";
            case "hybrid"   -> "h";
            case "gas"      -> "g";
            default -> null;
        };
    }
}