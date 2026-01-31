package com.home.sing.expense_chatbot_backend.service;

import com.home.sing.expense_chatbot_backend.dto.ExpenseRequest;
import com.home.sing.expense_chatbot_backend.dto.ExpenseResponse;
import com.home.sing.expense_chatbot_backend.model.Category;
import com.home.sing.expense_chatbot_backend.model.Expense;
import com.home.sing.expense_chatbot_backend.repository.ExpenseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ExpenseService {
    
    private final ExpenseRepository expenseRepository;
    private final CategoryService categoryService;
    
    @Transactional
    public ExpenseResponse createExpense(ExpenseRequest request) {
        Category category = categoryService.findCategoryEntityById(request.getCategoryId());
        
        Expense expense = new Expense();
        expense.setDescription(request.getDescription());
        expense.setAmount(request.getAmount());
        expense.setCategory(category);
        expense.setExpenseDate(request.getExpenseDate());
        expense.setNotes(request.getNotes());
        
        Expense saved = expenseRepository.save(expense);
        return mapToResponse(saved);
    }
    
    public List<ExpenseResponse> getAllExpenses() {
        return expenseRepository.findAllByOrderByExpenseDateDesc().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    public ExpenseResponse getExpenseById(Long id) {
        Expense expense = expenseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Expense not found with id: " + id));
        return mapToResponse(expense);
    }
    
    public List<ExpenseResponse> getExpensesByDateRange(LocalDate startDate, LocalDate endDate) {
        return expenseRepository.findByExpenseDateBetween(startDate, endDate).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    public List<ExpenseResponse> getExpensesByCategory(Long categoryId) {
        Category category = categoryService.findCategoryEntityById(categoryId);
        return expenseRepository.findByCategory(category).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    public BigDecimal getTotalExpenses(LocalDate startDate, LocalDate endDate) {
        BigDecimal total = expenseRepository.getTotalByDateRange(startDate, endDate);
        return total != null ? total : BigDecimal.ZERO;
    }
    
    public java.util.Optional<BigDecimal> getTotalExpensesByDateRange(LocalDate startDate, LocalDate endDate) {
        BigDecimal total = expenseRepository.getTotalByDateRange(startDate, endDate);
        return java.util.Optional.ofNullable(total);
    }
    
    public BigDecimal getTotalExpensesByCategory(Long categoryId, LocalDate startDate, LocalDate endDate) {
        Category category = categoryService.findCategoryEntityById(categoryId);
        BigDecimal total = expenseRepository.getTotalByCategoryAndDateRange(category, startDate, endDate);
        return total != null ? total : BigDecimal.ZERO;
    }
    
    @Transactional
    public ExpenseResponse updateExpense(Long id, ExpenseRequest request) {
        Expense expense = expenseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Expense not found with id: " + id));
        
        Category category = categoryService.findCategoryEntityById(request.getCategoryId());
        
        expense.setDescription(request.getDescription());
        expense.setAmount(request.getAmount());
        expense.setCategory(category);
        expense.setExpenseDate(request.getExpenseDate());
        expense.setNotes(request.getNotes());
        
        Expense updated = expenseRepository.save(expense);
        return mapToResponse(updated);
    }
    
    @Transactional
    public void deleteExpense(Long id) {
        if (!expenseRepository.existsById(id)) {
            throw new RuntimeException("Expense not found with id: " + id);
        }
        expenseRepository.deleteById(id);
    }
    
    private ExpenseResponse mapToResponse(Expense expense) {
        return new ExpenseResponse(
                expense.getId(),
                expense.getDescription(),
                expense.getAmount(),
                expense.getCategory().getName(),
                expense.getCategory().getId(),
                expense.getExpenseDate(),
                expense.getNotes(),
                expense.getCreatedAt(),
                expense.getUpdatedAt()
        );
    }
}