package com.motormasters.MotorMastersAI.adapter;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@Component
public class GeminiAdapter {

    @Value("${gemini.api.key}")
    private String apiKey;

    private final WebClient webClient;
    private final ObjectMapper objectMapper;

    public GeminiAdapter(WebClient.Builder webClientBuilder, ObjectMapper objectMapper) {
        this.webClient = webClientBuilder
                .baseUrl("https://generativelanguage.googleapis.com")
                .build();
        this.objectMapper = objectMapper;
    }

    public String analyzeListingText(String listingText) {
        String requestBody = """
                {
                  "contents": [
                    {
                      "parts": [
                        {
                          "text": "Esi automobilio skelbimo teksto analizės ekspertas. Išanalizuok šį skelbimo tekstą ir rask visus paminėtus defektus ar problemas. Grąžink JSON masyvą. Jei defektų nerasta, grąžink tuščią masyvą []. Kiekvienas elementas PRIVALO turėti šiuos laukus: {\\"type\\": \\"trumpas defekto pavadinimas angliškai\\", \\"matchedPhrase\\": \\"tikslus žodis ar frazė iš teksto kuri nurodė defektą\\", \\"severity\\": \\"LOW\\"|\\"MEDIUM\\"|\\"HIGH\\"}. Severity taisyklės: HIGH - variklio, pavarų dėžės, važiuoklės problemos, įtrūkimai; MEDIUM - rūdys, įlenkimai, dažų pažeidimai, padangų dėvėjimas; LOW - kosmetiniai įbrėžimai, salono pažeidimai. Grąžink TIK JSON masyvą, be jokio papildomo teksto. Skelbimo tekstas: %s"
                        }
                      ]
                    }
                  ]
                }
                """.formatted(listingText.replace("\"", "\\\""));

        try {
            String response = webClient.post()
                    .uri("/v1beta/models/gemini-2.5-flash:generateContent?key=" + apiKey)
                    .header("Content-Type", "application/json")
                    .bodyValue(requestBody)
                    .retrieve()
                    .onStatus(status -> status.isError(), clientResponse ->
                            clientResponse.bodyToMono(String.class)
                                    .map(body -> new RuntimeException("HTTP klaida: " + body))
                    )
                    .bodyToMono(String.class)
                    .block();

            JsonNode root = objectMapper.readTree(response);
            return root.path("candidates").get(0)
                    .path("content").path("parts").get(0)
                    .path("text").asText();

        } catch (Exception e) {
            e.printStackTrace();
            return "[]";
        }
    }

    public String analyzeDefects(String defectDescription) {
        String requestBody = """
                {
                  "contents": [
                    {
                      "parts": [
                        {
                          "text": "Esi automobilio defektų vertinimo ekspertas. Jei yra vienas defektas, grąžink jį JSON objektu. Jei yra keli defektai, grąžink JSON masyvą su objektais. Kiekvienas objektas PRIVALO atitikti šią struktūrą: {\\"type\\": \\"\\", \\"severity\\": \\"LOW\\"|\\"MEDIUM\\"|\\"HIGH\\", \\"impactType\\": \\"BODY\\"|\\"INTERIOR\\"|\\"CHASSIS\\"|\\"UNKNOWN\\", \\"priceImpactEur\\": 0.0, \\"priceImpactPct\\": 0.0, \\"impactUnknown\\": false}. Niekada negrąžink jokio papildomo teksto prieš arba po JSON. Defektai: %s"}
                       ]
                     }
                   ]
                 }
                """.formatted(defectDescription);

        try {
            System.out.println("Calling Gemini with key: " + apiKey);

            String response = webClient.post()
                    .uri("/v1beta/models/gemini-2.5-flash:generateContent?key=" + apiKey)
                    .header("Content-Type", "application/json")
                    .bodyValue(requestBody)
                    .retrieve()
                    .onStatus(status -> status.isError(), clientResponse ->
                            clientResponse.bodyToMono(String.class)
                                    .map(body -> new RuntimeException("HTTP klaida: " + body))
                    )
                    .bodyToMono(String.class)
                    .block();

            JsonNode root = objectMapper.readTree(response);
            String geminiText = root
                    .path("candidates")
                    .get(0)
                    .path("content")
                    .path("parts")
                    .get(0)
                    .path("text")
                    .asText();

            System.out.println("GEMINI RESPONSE: " + geminiText);

            return geminiText;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    public String generateRoiRecommendation(String prompt) {
        // Papildoma instrukcija Gemini, kad jis grąžintų griežtą JSON struktūrą
        String fullPrompt = prompt + """
             Atsakymą pateik TIK JSON formatu:
             {
               "recommendation": "SELL_AS_IS" | "REPAIR_THEN_SELL" | "EXPORT",
               "reasons": ["priežastis 1", "priežastis 2", "priežastis 3"],
               "version": "AI-v1.0"
             }
             """;

        String requestBody = """
            {
              "contents": [{
                "parts": [{ "text": "%s" }]
              }]
            }
            """.formatted(fullPrompt.replace("\"", "\\\"").replace("\n", "\\n"));

        try {
            String response = webClient.post()
                    .uri("/v1beta/models/gemini-2.5-flash:generateContent?key=" + apiKey)
                    .header("Content-Type", "application/json")
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            JsonNode root = objectMapper.readTree(response);
            return root.path("candidates").get(0)
                    .path("content").path("parts").get(0)
                    .path("text").asText().replaceAll("```json", "").replaceAll("```", "").trim();
        } catch (Exception e) {
            return "{\"recommendation\":\"NEED_MORE_DATA\", \"reasons\":[\"Klaida kreipiantis į AI\"], \"version\":\"v1.0\"}";
        }
    }
}