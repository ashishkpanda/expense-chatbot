package com.home.sing.expense_chatbot_backend.controller;

import com.home.sing.expense_chatbot_backend.health.OllamaHealthIndicator;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * Custom health endpoint to include Ollama service status
 */
@RestController
@RequestMapping("/api/health")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class HealthController {

    private final OllamaHealthIndicator ollamaHealthIndicator;

    @GetMapping
    public ResponseEntity<Map<String, Object>> getHealth() {
        Map<String, Object> health = new HashMap<>();
        
        // Get Ollama health
        Map<String, Object> ollamaHealth = ollamaHealthIndicator.checkHealth();
        health.put("ollama", ollamaHealth);
        
        // Overall status
        String ollamaStatus = (String) ollamaHealth.get("status");
        health.put("status", ollamaStatus);
        
        return ResponseEntity.ok(health);
    }
}
