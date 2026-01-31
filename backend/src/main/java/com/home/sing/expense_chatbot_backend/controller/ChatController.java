package com.home.sing.expense_chatbot_backend.controller;

import com.home.sing.expense_chatbot_backend.dto.ChatRequest;
import com.home.sing.expense_chatbot_backend.dto.ChatResponse;
import com.home.sing.expense_chatbot_backend.model.ChatMessage;
import com.home.sing.expense_chatbot_backend.service.AIService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ChatController {
    
    private final AIService aiService;
    
    @PostMapping
    public ResponseEntity<ChatResponse> chat(@Valid @RequestBody ChatRequest request) {
        ChatResponse response = aiService.chat(request);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/history/{sessionId}")
    public ResponseEntity<List<ChatMessage>> getChatHistory(@PathVariable String sessionId) {
        List<ChatMessage> history = aiService.getChatHistory(sessionId);
        return ResponseEntity.ok(history);
    }
}