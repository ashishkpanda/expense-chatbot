package com.home.sing.expense_chatbot_backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SavingsGoalResponse {
    
    private Long id;
    private String name;
    private String description;
    private BigDecimal targetAmount;
    private BigDecimal currentAmount;
    private BigDecimal remaining; // targetAmount - currentAmount
    private Integer progressPercentage; // (currentAmount / targetAmount) * 100
    private LocalDate targetDate;
    private BigDecimal monthlyContribution;
    private String status;
    private Long daysRemaining;
}
