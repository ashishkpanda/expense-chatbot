package com.home.sing.expense_chatbot_backend.service;

import com.home.sing.expense_chatbot_backend.dto.ChatRequest;
import com.home.sing.expense_chatbot_backend.dto.ChatResponse;
import com.home.sing.expense_chatbot_backend.model.ChatMessage;
import com.home.sing.expense_chatbot_backend.repository.ChatMessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AIService {
    
    private final ChatClient chatClient;
    private final ChatMessageRepository chatMessageRepository;
    private final ExpenseService expenseService;
    private final BudgetService budgetService;
    private final SavingsGoalService savingsGoalService;
    
    @Transactional
    public ChatResponse chat(ChatRequest request) {
        // Generate or use existing session ID
        String sessionId = request.getSessionId();
        if (sessionId == null || sessionId.isEmpty()) {
            sessionId = UUID.randomUUID().toString();
        }
        
        // Save user message
        ChatMessage userMessage = new ChatMessage();
        userMessage.setRole(ChatMessage.MessageRole.USER);
        userMessage.setContent(request.getMessage());
        userMessage.setSessionId(sessionId);
        chatMessageRepository.save(userMessage);
        
        // Get conversation history (last 5 messages for context)
        List<ChatMessage> history = chatMessageRepository
                .findTop10BySessionIdOrderByCreatedAtDesc(sessionId);
        
        // Build context with financial data
        String contextInfo = buildFinancialContext();
        
        // Create prompt with context
        String enhancedPrompt = contextInfo + "\n\nUser: " + request.getMessage();
        
        // Call Ollama via Spring AI ChatClient
        String aiResponse = chatClient.prompt()
                .user(enhancedPrompt)
                .call()
                .content();
        
        // Save AI response
        ChatMessage assistantMessage = new ChatMessage();
        assistantMessage.setRole(ChatMessage.MessageRole.ASSISTANT);
        assistantMessage.setContent(aiResponse);
        assistantMessage.setSessionId(sessionId);
        chatMessageRepository.save(assistantMessage);
        
        return new ChatResponse(aiResponse, sessionId);
    }
    
    /**
     * Build context with current financial data for AI
     */
    private String buildFinancialContext() {
        StringBuilder context = new StringBuilder();
        context.append("Financial Context:\n");
        
        try {
            // Current month expenses
            LocalDate now = LocalDate.now();
            LocalDate startOfMonth = now.withDayOfMonth(1);
            LocalDate endOfMonth = now.withDayOfMonth(now.lengthOfMonth());
            
            var monthlyTotal = expenseService.getTotalExpenses(startOfMonth, endOfMonth);
            context.append("- Total expenses this month: $").append(monthlyTotal).append("\n");
            
            // Recent expenses (last 5)
            var recentExpenses = expenseService.getAllExpenses();
            if (!recentExpenses.isEmpty()) {
                context.append("- Recent expenses:\n");
                recentExpenses.stream().limit(5).forEach(e -> 
                    context.append("  * ").append(e.getDescription())
                           .append(": $").append(e.getAmount())
                           .append(" (").append(e.getCategoryName()).append(")\n")
                );
            }
            
            // Active savings goals
            var activeGoals = savingsGoalService.getActiveSavingsGoals();
            if (!activeGoals.isEmpty()) {
                context.append("- Active savings goals:\n");
                activeGoals.forEach(g -> 
                    context.append("  * ").append(g.getName())
                           .append(": $").append(g.getCurrentAmount())
                           .append(" / $").append(g.getTargetAmount())
                           .append(" (").append(g.getProgressPercentage()).append("%)\n")
                );
            }
            
        } catch (Exception e) {
            context.append("- Unable to fetch financial data\n");
        }
        
        return context.toString();
    }
    
    /**
     * Get chat history for a session
     */
    public List<ChatMessage> getChatHistory(String sessionId) {
        return chatMessageRepository.findBySessionIdOrderByCreatedAtAsc(sessionId);
    }
}