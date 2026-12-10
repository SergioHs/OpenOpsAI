package spring.ai.example.spring_ai_demo.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class GeminiService {
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Value("${gemini.api.key:}")
    private String apiKey;

    @Value("${gemini.model:gemini-2.0-flash}")
    private String model;

    private static final String GEMINI_API_URL = "https://generativelanguage.googleapis.com/v1beta/models/{model}:generateContent";

    public GeminiService(RestTemplate restTemplate, ObjectMapper objectMapper) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
    }

    public String chat(String message) {
        try {
            String payload = buildPayload(message);
            String url = GEMINI_API_URL.replace("{model}", model) + "?key=" + apiKey;
            
            String response = restTemplate.postForObject(url, payload, String.class);
            return extractResponse(response);
        } catch (Exception e) {
            return "Error calling Gemini: " + e.getMessage();
        }
    }

    private String buildPayload(String message) throws Exception {
        // Usar LinkedHashMap para manter ordem do JSON
        java.util.LinkedHashMap<String, Object> map = new java.util.LinkedHashMap<>();
        java.util.LinkedHashMap<String, Object> content = new java.util.LinkedHashMap<>();
        java.util.LinkedHashMap<String, Object> part = new java.util.LinkedHashMap<>();
        
        part.put("text", message);
        
        java.util.LinkedHashMap<String, Object>[] parts = new java.util.LinkedHashMap[]{part};
        content.put("parts", parts);
        
        java.util.LinkedHashMap<String, Object>[] contents = new java.util.LinkedHashMap[]{content};
        map.put("contents", contents);
        
        return objectMapper.writeValueAsString(map);
    }

    private String extractResponse(String response) throws Exception {
        JsonNode root = objectMapper.readTree(response);
        JsonNode candidates = root.path("candidates");
        if (candidates.isArray() && candidates.size() > 0) {
            JsonNode content = candidates.get(0).path("content");
            JsonNode parts = content.path("parts");
            if (parts.isArray() && parts.size() > 0) {
                return parts.get(0).path("text").asText();
            }
        }
        return "No response generated";
    }
}
