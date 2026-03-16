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

//    @PostConstruct
//    public void init() {
//        System.out.println("API KEY: " + apiKey);
//    }

    public String analyzeDefects(String defectDescription) {
        String requestBody = """
                {
                  "contents": [
                    {
                      "parts": [
                        {
                          "text": "Esi automobilio defektų vertinimo ekspertas. Įvertink šį defektą. Tavo atsakymas PRIVALO būti griežtai JSON formatu, atitinkančiu šią struktūrą: {\\"type\\": \\"\\", \\"severity\\": \\"LOW\\"|\\"MEDIUM\\"|\\"HIGH\\", \\"impactType\\": \\"BODY\\"|\\"INTERIOR\\"|\\"CHASSIS\\"|\\"UNKNOWN\\", \\"priceImpactEur\\": 0.0, \\"priceImpactPct\\": 0.0, \\"impactUnknown\\": false}. Niekada negrąžink jokio papildomo teksto prieš arba po JSON. Defektas: %s"}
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
}