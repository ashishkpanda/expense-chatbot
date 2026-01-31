package com.home.sing.expense_chatbot_backend.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AIConfig {
    
    /**
     * Creates a ChatClient bean for interacting with Ollama
     * ChatModel is auto-configured by Spring AI based on application.properties
     */
    @Bean
    public ChatClient chatClient(ChatModel chatModel) {
        return ChatClient.builder(chatModel)
                .defaultSystem("""
                    You are a helpful financial assistant for an expense tracking application.
                    You help users:
                    - Track and analyze their expenses
                    - Understand spending patterns by category
                    - Create and manage budgets
                    - Set savings goals and track progress
                    - Get insights and recommendations
                    Keep responses concise but informative.
                    """)
                .build();
    }
}
