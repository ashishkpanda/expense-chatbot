package com.home.sing.expense_chatbot_backend.controller;

import com.home.sing.expense_chatbot_backend.dto.SavingsGoalRequest;
import com.home.sing.expense_chatbot_backend.dto.SavingsGoalResponse;
import com.home.sing.expense_chatbot_backend.service.SavingsGoalService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/savings-goals")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class SavingsGoalController {
    
    private final SavingsGoalService savingsGoalService;
    
    @PostMapping
    public ResponseEntity<SavingsGoalResponse> createSavingsGoal(
            @Valid @RequestBody SavingsGoalRequest request) {
        SavingsGoalResponse response = savingsGoalService.createSavingsGoal(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @GetMapping
    public ResponseEntity<List<SavingsGoalResponse>> getAllSavingsGoals(
            @RequestParam(required = false, defaultValue = "false") boolean activeOnly) {
        
        if (activeOnly) {
            return ResponseEntity.ok(savingsGoalService.getActiveSavingsGoals());
        }
        
        return ResponseEntity.ok(savingsGoalService.getAllSavingsGoals());
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<SavingsGoalResponse> getSavingsGoalById(@PathVariable Long id) {
        SavingsGoalResponse goal = savingsGoalService.getSavingsGoalById(id);
        return ResponseEntity.ok(goal);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<SavingsGoalResponse> updateSavingsGoal(
            @PathVariable Long id,
            @Valid @RequestBody SavingsGoalRequest request) {
        SavingsGoalResponse updated = savingsGoalService.updateSavingsGoal(id, request);
        return ResponseEntity.ok(updated);
    }
    
    @PostMapping("/{id}/contribute")
    public ResponseEntity<SavingsGoalResponse> addContribution(
            @PathVariable Long id,
            @RequestParam BigDecimal amount) {
        SavingsGoalResponse updated = savingsGoalService.addContribution(id, amount);
        return ResponseEntity.ok(updated);
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSavingsGoal(@PathVariable Long id) {
        savingsGoalService.deleteSavingsGoal(id);
        return ResponseEntity.noContent().build();
    }
}