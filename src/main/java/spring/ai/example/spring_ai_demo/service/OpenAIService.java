package spring.ai.example.spring_ai_demo.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpEntity;

@Service
public class OpenAIService {
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Value("${openai.api.key:}")
    private String apiKey;

    @Value("${openai.model:gpt-4o-mini}")
    private String model;

    private static final String OPENAI_API_URL = "https://api.openai.com/v1/chat/completions";

    public OpenAIService(RestTemplate restTemplate, ObjectMapper objectMapper) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
    }

    public void setModel(String newModel) {
        this.model = newModel;
    }

    public String getModel() {
        return this.model;
    }

    public String chat(String message) {
        try {
            String payload = buildPayload(message);
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(apiKey);
            headers.set("Content-Type", "application/json");
            
            HttpEntity<String> entity = new HttpEntity<>(payload, headers);
            String response = restTemplate.postForObject(OPENAI_API_URL, entity, String.class);
            return extractResponse(response);
        } catch (Exception e) {
            String error = e.getMessage();
            return "Error calling OpenAI API: " + (error != null ? error : "Unknown error");
        }
    }

    private String buildPayload(String message) throws Exception {
        java.util.LinkedHashMap<String, Object> map = new java.util.LinkedHashMap<>();
        
        java.util.LinkedHashMap<String, String> msg = new java.util.LinkedHashMap<>();
        msg.put("role", "user");
        msg.put("content", message);
        
        java.util.LinkedHashMap<String, String>[] messages = new java.util.LinkedHashMap[]{msg};
        map.put("messages", messages);
        map.put("model", model);
        map.put("temperature", 0.7);
        map.put("max_tokens", 1024);
        
        return objectMapper.writeValueAsString(map);
    }

    private String extractResponse(String response) throws Exception {
        JsonNode root = objectMapper.readTree(response);
        JsonNode choices = root.path("choices");
        if (choices.isArray() && choices.size() > 0) {
            JsonNode message = choices.get(0).path("message");
            return message.path("content").asText();
        }
        return "No response generated";
    }
}
