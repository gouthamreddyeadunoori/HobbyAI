
package com.hobbyai.backend.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hobbyai.backend.dto.HobbyRecommendation;
import com.hobbyai.backend.dto.RecommendationResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Service
public class GeminiService {

    private final RestClient restClient;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final String apiKey;
    private final String model;

    public GeminiService(
            @Value("${gemini.api.key}") String apiKey,
            @Value("${gemini.api.model}") String model) {

        this.apiKey = apiKey;
        this.model = model;

        this.restClient = RestClient.builder()
                .baseUrl("https://generativelanguage.googleapis.com")
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    public RecommendationResponse recommend(List<String> hobbies) {

        String prompt = """
                You are HobbyAI, an intelligent hobby recommendation assistant.

                The user's existing hobbies are:
                %s

                Recommend exactly 3 NEW hobbies.
                Do not repeat the existing hobbies.

                For each recommendation provide:
                1. Hobby name.
                2. A concise explanation (maximum 2 sentences) of why it matches.
                3. Two simple beginner steps.

                Keep all responses concise.
                Return exactly 3 recommendations.
                Ensure the JSON is complete and valid.
                Return only JSON in this structure:
                {
                  "recommendations": [
                    {
                      "name": "Hobby name",
                      "reason": "Explanation",
                      "gettingStarted": "Beginner steps"
                    }
                  ]
                }
                """.formatted(String.join(", ", hobbies));

        Map<String, Object> requestBody = Map.of(
                "contents", List.of(
                        Map.of("parts", List.of(
                                Map.of("text", prompt)
                        ))
                ),
                "generationConfig", Map.of(
                        "responseMimeType", "application/json",
                        "temperature", 0.7,
                        "maxOutputTokens", 2048
                )
        );

        String responseBody = restClient.post()
                .uri("/v1beta/models/{model}:generateContent", model)
                .header("x-goog-api-key", apiKey)
                .body(requestBody)
                .retrieve()
                .body(String.class);

        try {
            JsonNode response = objectMapper.readTree(responseBody);

            JsonNode candidates = response.path("candidates");

            if (!candidates.isArray() || candidates.isEmpty()) {
                throw new IllegalStateException("Gemini returned an empty response.");
            }

            String generatedText = candidates.get(0)
                    .path("content")
                    .path("parts")
                    .get(0)
                    .path("text")
                    .asText();

            RecommendationResponse result = objectMapper.readValue(
                    generatedText,
                    RecommendationResponse.class
            );

            if (result.recommendations() == null ||
                    result.recommendations().size() != 3) {
                throw new IllegalStateException(
                        "AI did not return exactly three recommendations."
                );
            }

            return result;

        } catch (Exception exception) {
            throw new IllegalStateException(
                    "Could not process the AI response.", exception
            );
        }
    }
}
