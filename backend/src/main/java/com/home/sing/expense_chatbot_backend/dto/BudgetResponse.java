package com.home.sing.expense_chatbot_backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.YearMonth;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BudgetResponse {
    
    private Long id;
    private String categoryName;
    private Long categoryId;
    private BigDecimal amount;
    private BigDecimal spent; // Actual spending in this period
    private BigDecimal remaining; // Budget - spent
    private YearMonth period;
    private String notes;
}
