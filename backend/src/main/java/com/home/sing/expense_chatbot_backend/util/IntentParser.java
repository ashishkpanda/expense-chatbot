package com.home.sing.expense_chatbot_backend.util;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Utility class to parse user intents from natural language chat messages
 * Detects: expense creation, budget setting, goal updates, and queries
 */
public class IntentParser {
    
    // Intent types
    public static final String INTENT_ADD_EXPENSE = "add_expense";
    public static final String INTENT_SET_BUDGET = "set_budget";
    public static final String INTENT_UPDATE_GOAL = "update_goal";
    public static final String INTENT_QUERY_EXPENSES = "query_expenses";
    public static final String INTENT_QUERY_BUDGET = "query_budget";
    public static final String INTENT_GENERAL = "general";
    
    // Category keywords mapping
    private static final java.util.Map<String, String> CATEGORY_KEYWORDS = java.util.Map.ofEntries(
        // Food & Dining
        java.util.Map.entry("food", "Food"),
        java.util.Map.entry("lunch", "Food"),
        java.util.Map.entry("breakfast", "Food"),
        java.util.Map.entry("dinner", "Food"),
        java.util.Map.entry("restaurant", "Food"),
        java.util.Map.entry("groceries", "Food"),
        java.util.Map.entry("cafe", "Food"),
        java.util.Map.entry("pizza", "Food"),
        java.util.Map.entry("eating", "Food"),
        
        // Transport
        java.util.Map.entry("transport", "Transportation"),
        java.util.Map.entry("taxi", "Transportation"),
        java.util.Map.entry("uber", "Transportation"),
        java.util.Map.entry("bus", "Transportation"),
        java.util.Map.entry("train", "Transportation"),
        java.util.Map.entry("mrt", "Transportation"),
        java.util.Map.entry("gas", "Transportation"),
        java.util.Map.entry("fuel", "Transportation"),
        java.util.Map.entry("petrol", "Transportation"),
        java.util.Map.entry("parking", "Transportation"),
        java.util.Map.entry("driving", "Transportation"),
        java.util.Map.entry("car", "Transportation"),
        
        // Entertainment
        java.util.Map.entry("movie", "Entertainment"),
        java.util.Map.entry("cinema", "Entertainment"),
        java.util.Map.entry("game", "Entertainment"),
        java.util.Map.entry("concert", "Entertainment"),
        java.util.Map.entry("show", "Entertainment"),
        java.util.Map.entry("entertainment", "Entertainment"),
        java.util.Map.entry("fun", "Entertainment"),
        java.util.Map.entry("ticket", "Entertainment"),
        
        // Utilities
        java.util.Map.entry("electricity", "Utilities"),
        java.util.Map.entry("water", "Utilities"),
        java.util.Map.entry("internet", "Utilities"),
        java.util.Map.entry("phone", "Utilities"),
        java.util.Map.entry("bill", "Utilities"),
        java.util.Map.entry("utilities", "Utilities"),
        java.util.Map.entry("rent", "Utilities"),
        
        // Health
        java.util.Map.entry("medicine", "Health"),
        java.util.Map.entry("doctor", "Health"),
        java.util.Map.entry("hospital", "Health"),
        java.util.Map.entry("pharmacy", "Health"),
        java.util.Map.entry("health", "Health"),
        java.util.Map.entry("dental", "Health")
    );
    
    /**
     * Parse user message and extract intent with details
     */
    public static ParsedIntent parseIntent(String message) {
        if (message == null || message.trim().isEmpty()) {
            return new ParsedIntent(INTENT_GENERAL, null);
        }
        
        String lowerMsg = message.toLowerCase();
        
        // Check for expense creation intent
        if (containsExpenseKeywords(lowerMsg)) {
            return parseExpenseIntent(message);
        }
        
        // Check for budget setting intent
        if (containsBudgetKeywords(lowerMsg)) {
            return parseBudgetIntent(message);
        }
        
        // Check for goal update intent
        if (containsGoalKeywords(lowerMsg)) {
            return parseGoalIntent(message);
        }
        
        // Check for query intents
        if (containsQueryExpenseKeywords(lowerMsg)) {
            return new ParsedIntent(INTENT_QUERY_EXPENSES, message);
        }
        
        if (containsQueryBudgetKeywords(lowerMsg)) {
            return new ParsedIntent(INTENT_QUERY_BUDGET, message);
        }
        
        return new ParsedIntent(INTENT_GENERAL, message);
    }
    
    /**
     * Parse expense creation from message like "I spent $50 on lunch"
     */
    private static ParsedIntent parseExpenseIntent(String message) {
        ExpenseData expenseData = new ExpenseData();
        
        // Extract amount
        BigDecimal amount = extractAmount(message);
        if (amount == null) {
            return new ParsedIntent(INTENT_GENERAL, message);
        }
        expenseData.setAmount(amount);
        
        // Extract category
        String category = suggestCategory(message);
        expenseData.setCategory(category != null ? category : "Other");
        
        // Extract description
        String description = extractDescription(message);
        expenseData.setDescription(description);
        expenseData.setExpenseDate(LocalDate.now());
        
        return new ParsedIntent(INTENT_ADD_EXPENSE, expenseData);
    }
    
    /**
     * Parse budget setting from message like "Set food budget to $500"
     */
    private static ParsedIntent parseBudgetIntent(String message) {
        BudgetData budgetData = new BudgetData();
        
        // Extract amount
        BigDecimal amount = extractAmount(message);
        if (amount == null) {
            return new ParsedIntent(INTENT_GENERAL, message);
        }
        budgetData.setAmount(amount);
        
        // Extract category
        String category = suggestCategory(message);
        budgetData.setCategory(category != null ? category : "Other");
        budgetData.setPeriod(java.time.YearMonth.now().toString()); // Current month, e.g. "2026-11"
        
        return new ParsedIntent(INTENT_SET_BUDGET, budgetData);
    }
    
    /**
     * Parse goal update from message like "I saved $200 towards japan trip"
     */
    private static ParsedIntent parseGoalIntent(String message) {
        GoalData goalData = new GoalData();
        
        // Extract amount
        BigDecimal amount = extractAmount(message);
        if (amount == null) {
            return new ParsedIntent(INTENT_GENERAL, message);
        }
        goalData.setAmount(amount);
        
        // Extract goal name from context
        goalData.setGoalName(extractGoalName(message));
        
        return new ParsedIntent(INTENT_UPDATE_GOAL, goalData);
    }
    
    /**
     * Extract amount from message (e.g., $50, 50, 50.00)
     */
    public static BigDecimal extractAmount(String message) {
        if (message == null) return null;
        
        // Pattern: $XX.XX or XX.XX or just XX
        Pattern pattern = Pattern.compile("[\\$]?\\b(\\d+(?:\\.\\d{2})?)\\b");
        Matcher matcher = pattern.matcher(message);
        
        if (matcher.find()) {
            try {
                return new BigDecimal(matcher.group(1));
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }
    
    /**
     * Suggest category based on keywords in message
     */
    public static String suggestCategory(String message) {
        if (message == null) return null;
        
        String lowerMsg = message.toLowerCase();
        
        for (java.util.Map.Entry<String, String> entry : CATEGORY_KEYWORDS.entrySet()) {
            if (lowerMsg.contains(entry.getKey())) {
                return entry.getValue();
            }
        }
        
        return null;
    }
    
    /**
     * Extract description from message (remove amount and category keywords)
     */
    private static String extractDescription(String message) {
        // Remove amount
        String desc = message.replaceAll("[\\$]?\\d+(?:\\.\\d{2})?", "").trim();
        
        // Remove common keywords
        desc = desc.replaceAll("(?i)\\b(spent|paid|cost|bought|on|for)\\b", "").trim();
        
        return desc.length() > 0 ? desc : "Expense";
    }
    
    /**
     * Extract goal name from message
     */
    private static String extractGoalName(String message) {
        // Simple extraction - can be improved
        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile("(?:towards?|for|goal|save.*?\\b)(\\w+(?:\\s+\\w+)?)");
        java.util.regex.Matcher matcher = pattern.matcher(message.toLowerCase());
        
        if (matcher.find()) {
            return matcher.group(1).trim();
        }
        
        return "Savings Goal";
    }
    
    // Helper methods for keyword detection
    private static boolean containsExpenseKeywords(String msg) {
        return msg.matches(".*\\b(spent|paid|cost|bought|spent on|pay for|paying)\\b.*");
    }
    
    private static boolean containsBudgetKeywords(String msg) {
        return msg.matches(".*\\b(set.*budget|budget.*to|allocate.*for)\\b.*");
    }
    
    private static boolean containsGoalKeywords(String msg) {
        return msg.matches(".*\\b(saved|save.*towards?|added.*to goal)\\b.*");
    }
    
    private static boolean containsQueryExpenseKeywords(String msg) {
        return msg.matches(".*\\b(spent|expenses|what did|how much|total)\\b.*");
    }
    
    private static boolean containsQueryBudgetKeywords(String msg) {
        return msg.matches(".*\\b(budget|budgeted|allocation)\\b.*");
    }
    
    // Data classes
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ParsedIntent {
        private String intent;
        private Object data;
    }
    
    @Data
    @NoArgsConstructor
    public static class ExpenseData {
        private BigDecimal amount;
        private String category;
        private String description;
        private LocalDate expenseDate;
    }
    
    @Data
    @NoArgsConstructor
    public static class BudgetData {
        private BigDecimal amount;
        private String category;
        private String period;
    }
    
    @Data
    @NoArgsConstructor
    public static class GoalData {
        private BigDecimal amount;
        private String goalName;
    }
}
