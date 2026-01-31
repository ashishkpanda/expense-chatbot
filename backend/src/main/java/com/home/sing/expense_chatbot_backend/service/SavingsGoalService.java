package com.home.sing.expense_chatbot_backend.service;

import com.home.sing.expense_chatbot_backend.dto.SavingsGoalRequest;
import com.home.sing.expense_chatbot_backend.dto.SavingsGoalResponse;
import com.home.sing.expense_chatbot_backend.model.SavingsGoal;
import com.home.sing.expense_chatbot_backend.repository.SavingsGoalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SavingsGoalService {
    
    private final SavingsGoalRepository savingsGoalRepository;
    
    @Transactional
    public SavingsGoalResponse createSavingsGoal(SavingsGoalRequest request) {
        SavingsGoal goal = new SavingsGoal();
        goal.setName(request.getName());
        goal.setDescription(request.getDescription());
        goal.setTargetAmount(request.getTargetAmount());
        goal.setCurrentAmount(BigDecimal.ZERO);
        goal.setTargetDate(request.getTargetDate());
        goal.setStatus(SavingsGoal.Status.ACTIVE);
        
        SavingsGoal saved = savingsGoalRepository.save(goal);
        return mapToResponse(saved);
    }
    
    public List<SavingsGoalResponse> getAllSavingsGoals() {
        return savingsGoalRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    public List<SavingsGoalResponse> getActiveSavingsGoals() {
        return savingsGoalRepository.findActiveGoals().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    public SavingsGoalResponse getSavingsGoalById(Long id) {
        SavingsGoal goal = savingsGoalRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Savings goal not found with id: " + id));
        return mapToResponse(goal);
    }
    
    @Transactional
    public SavingsGoalResponse updateSavingsGoal(Long id, SavingsGoalRequest request) {
        SavingsGoal goal = savingsGoalRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Savings goal not found with id: " + id));
        
        goal.setName(request.getName());
        goal.setDescription(request.getDescription());
        goal.setTargetAmount(request.getTargetAmount());
        goal.setTargetDate(request.getTargetDate());
        
        SavingsGoal updated = savingsGoalRepository.save(goal);
        return mapToResponse(updated);
    }
    
    @Transactional
    public SavingsGoalResponse updateProgress(Long id, BigDecimal amount) {
        SavingsGoal goal = savingsGoalRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Savings goal not found with id: " + id));
        
        goal.setCurrentAmount(amount);
        
        // Auto-complete if target reached
        if (amount.compareTo(goal.getTargetAmount()) >= 0) {
            goal.setStatus(SavingsGoal.Status.COMPLETED);
        }
        
        SavingsGoal updated = savingsGoalRepository.save(goal);
        return mapToResponse(updated);
    }
    
    @Transactional
    public SavingsGoalResponse addContribution(Long id, BigDecimal contribution) {
        SavingsGoal goal = savingsGoalRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Savings goal not found with id: " + id));
        
        BigDecimal newAmount = goal.getCurrentAmount().add(contribution);
        return updateProgress(id, newAmount);
    }
    
    @Transactional
    public void deleteSavingsGoal(Long id) {
        if (!savingsGoalRepository.existsById(id)) {
            throw new RuntimeException("Savings goal not found with id: " + id);
        }
        savingsGoalRepository.deleteById(id);
    }
    
    private SavingsGoalResponse mapToResponse(SavingsGoal goal) {
        BigDecimal remaining = goal.getTargetAmount().subtract(goal.getCurrentAmount());
        
        // Calculate progress percentage
        int progressPercentage = 0;
        if (goal.getTargetAmount().compareTo(BigDecimal.ZERO) > 0) {
            progressPercentage = goal.getCurrentAmount()
                    .multiply(BigDecimal.valueOf(100))
                    .divide(goal.getTargetAmount(), 0, RoundingMode.HALF_UP)
                    .intValue();
        }
        
        // Calculate days remaining
        long daysRemaining = ChronoUnit.DAYS.between(LocalDate.now(), goal.getTargetDate());
        
        return new SavingsGoalResponse(
                goal.getId(),
                goal.getName(),
                goal.getDescription(),
                goal.getTargetAmount(),
                goal.getCurrentAmount(),
                remaining,
                progressPercentage,
                goal.getTargetDate(),
                BigDecimal.ZERO,
                goal.getStatus().name(),
                daysRemaining
        );
    }
}