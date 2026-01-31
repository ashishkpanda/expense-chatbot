package com.home.sing.expense_chatbot_backend.service;

import com.home.sing.expense_chatbot_backend.dto.ChatRequest;
import com.home.sing.expense_chatbot_backend.dto.ChatResponse;
import com.home.sing.expense_chatbot_backend.dto.ExpenseRequest;
import com.home.sing.expense_chatbot_backend.dto.BudgetRequest;
import com.home.sing.expense_chatbot_backend.model.ChatMessage;
import com.home.sing.expense_chatbot_backend.model.Category;
import com.home.sing.expense_chatbot_backend.repository.ChatMessageRepository;
import com.home.sing.expense_chatbot_backend.util.IntentParser;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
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
    private final CategoryService categoryService;
    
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
        
        // Parse user intent
        IntentParser.ParsedIntent intent = IntentParser.parseIntent(request.getMessage());
        String aiResponse = "";
        
        // Handle intent-based actions
        if (IntentParser.INTENT_ADD_EXPENSE.equals(intent.getIntent())) {
            aiResponse = handleAddExpense((IntentParser.ExpenseData) intent.getData(), request.getMessage());
        } else if (IntentParser.INTENT_SET_BUDGET.equals(intent.getIntent())) {
            aiResponse = handleSetBudget((IntentParser.BudgetData) intent.getData(), request.getMessage());
        } else {
            // Default: Get AI response with financial context
            String contextInfo = buildFinancialContext();
            String enhancedPrompt = contextInfo + "\n\nUser: " + request.getMessage();
            
            aiResponse = chatClient.prompt()
                    .user(enhancedPrompt)
                    .call()
                    .content();
        }
        
        // Save AI response
        ChatMessage assistantMessage = new ChatMessage();
        assistantMessage.setRole(ChatMessage.MessageRole.ASSISTANT);
        assistantMessage.setContent(aiResponse);
        assistantMessage.setSessionId(sessionId);
        chatMessageRepository.save(assistantMessage);
        
        return new ChatResponse(aiResponse, sessionId);
    }
    
    /**
     * Handle expense creation from natural language
     */
    private String handleAddExpense(IntentParser.ExpenseData data, String originalMessage) {
        try {
            if (data.getAmount() == null) {
                return "I couldn't parse the amount. Try saying something like 'I spent $50 on lunch'";
            }
            
            // Find category by name
            Category category = categoryService.findByName(data.getCategory());
            if (category == null) {
                // Create default category if not found
                category = categoryService.getOrCreateDefaultCategory(data.getCategory());
            }
            
            // Create expense
            ExpenseRequest expenseRequest = new ExpenseRequest();
            expenseRequest.setCategoryId(category.getId());
            expenseRequest.setAmount(data.getAmount());
            expenseRequest.setDescription(data.getDescription());
            expenseRequest.setExpenseDate(data.getExpenseDate());
            expenseRequest.setNotes("Created via chat");
            
            var response = expenseService.createExpense(expenseRequest);
            
            return String.format("✅ Added! %s expense of $%.2f for '%s'. Total spent this month: $%.2f",
                    data.getCategory(),
                    data.getAmount(),
                    data.getDescription(),
                    expenseService.getTotalExpenses(
                            LocalDate.now().withDayOfMonth(1),
                            LocalDate.now().withDayOfMonth(LocalDate.now().lengthOfMonth())
                    ));
        } catch (Exception e) {
            return "Sorry, I couldn't add that expense. Could you try again? (e.g., 'I spent $50 on lunch')";
        }
    }
    
    /**
     * Handle budget creation from natural language
     */
    private String handleSetBudget(IntentParser.BudgetData data, String originalMessage) {
        try {
            if (data.getAmount() == null) {
                return "I couldn't parse the budget amount. Try saying 'Set food budget to $500'";
            }
            
            // Find category by name
            Category category = categoryService.findByName(data.getCategory());
            if (category == null) {
                return String.format("I don't recognize the '%s' category. Available categories: Food, Transportation, Entertainment, Utilities, Health", 
                        data.getCategory());
            }
            
            // Create budget
            BudgetRequest budgetRequest = new BudgetRequest();
            budgetRequest.setCategoryId(category.getId());
            budgetRequest.setAmount(data.getAmount());
            budgetRequest.setPeriod(YearMonth.now());
            budgetRequest.setNotes("Created via chat");
            
            var response = budgetService.createBudget(budgetRequest);
            
            return String.format("✅ Budget set! %s category now has a $%.2f budget for this month.",
                    data.getCategory(),
                    data.getAmount());
        } catch (Exception e) {
            if (e.getMessage() != null && e.getMessage().contains("already exists")) {
                return String.format("Budget for %s already exists this month. Would you like me to update it?", 
                        data.getCategory());
            }
            return "Sorry, I couldn't set that budget. Try again: 'Set food budget to $500'";
        }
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