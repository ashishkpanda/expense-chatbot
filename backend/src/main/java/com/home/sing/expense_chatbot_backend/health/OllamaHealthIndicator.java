package com.home.sing.expense_chatbot_backend.health;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

/**
 * Custom health indicator for Ollama service
 * Checks if Ollama is running and accessible
 */
@Slf4j
@Component("ollama")
@RequiredArgsConstructor
public class OllamaHealthIndicator {

    @Value("${spring.ai.ollama.base-url}")
    private String ollamaBaseUrl;

    @Value("${spring.ai.ollama.chat.options.model}")
    private String ollamaModel;

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(3))
            .build();

    /**
     * Check Ollama service health
     * @return Map with status and details
     */
    public Map<String, Object> checkHealth() {
        Map<String, Object> health = new HashMap<>();
        
        try {
            // Try to connect to Ollama API
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(ollamaBaseUrl + "/api/tags"))
                    .timeout(Duration.ofSeconds(3))
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                health.put("status", "UP");
                health.put("service", "Ollama");
                health.put("url", ollamaBaseUrl);
                health.put("model", ollamaModel);
                log.debug("Ollama service is UP");
            } else {
                health.put("status", "DOWN");
                health.put("error", "Received status code: " + response.statusCode());
                health.put("url", ollamaBaseUrl);
                log.warn("Ollama service returned status: {}", response.statusCode());
            }
        } catch (Exception e) {
            health.put("status", "DOWN");
            health.put("error", e.getMessage());
            health.put("url", ollamaBaseUrl);
            log.error("Ollama service health check failed", e);
        }

        return health;
    }
}
