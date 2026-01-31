package com.home.sing.expense_chatbot_backend.service;

import com.home.sing.expense_chatbot_backend.dto.BudgetRequest;
import com.home.sing.expense_chatbot_backend.dto.BudgetResponse;
import com.home.sing.expense_chatbot_backend.model.Budget;
import com.home.sing.expense_chatbot_backend.model.Category;
import com.home.sing.expense_chatbot_backend.repository.BudgetRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BudgetService {
    
    private final BudgetRepository budgetRepository;
    private final CategoryService categoryService;
    private final ExpenseService expenseService;
    
    @Transactional
    public BudgetResponse createBudget(BudgetRequest request) {
        Category category = categoryService.findCategoryEntityById(request.getCategoryId());
        
        if (budgetRepository.findByCategoryAndPeriod(category, request.getPeriod()).isPresent()) {
            throw new RuntimeException("Budget already exists for category '" + 
                category.getName() + "' in period " + request.getPeriod());
        }
        
        Budget budget = new Budget();
        budget.setCategory(category);
        budget.setAmount(request.getAmount());
        budget.setPeriod(request.getPeriod());
        budget.setNotes(request.getNotes());
        
        budgetRepository.save(budget);
        return mapToResponse(budget);
    }
    
    public List<BudgetResponse> getAllBudgets() {
        return budgetRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    public List<BudgetResponse> getBudgetsByPeriod(YearMonth period) {
        return budgetRepository.findByPeriod(period).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    public BudgetResponse getBudgetById(Long id) {
        Budget budget = budgetRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Budget not found with id: " + id));
        return mapToResponse(budget);
    }
    
    @Transactional
    public BudgetResponse updateBudget(Long id, BudgetRequest request) {
        Budget budget = budgetRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Budget not found with id: " + id));
        
        budget.setAmount(request.getAmount());
        budget.setPeriod(request.getPeriod());
        budget.setNotes(request.getNotes());
        budgetRepository.save(budget);
        
        return mapToResponse(budget);
    }
    
    @Transactional
    public void deleteBudget(Long id) {
        budgetRepository.deleteById(id);
    }
    
    private BudgetResponse mapToResponse(Budget budget) {
        // Calculate actual spending for this budget period
        LocalDate startDate = budget.getPeriod().atDay(1);
        LocalDate endDate = budget.getPeriod().atEndOfMonth();
        
        BigDecimal spent = expenseService.getTotalExpensesByDateRange(startDate, endDate)
                .orElse(BigDecimal.ZERO);
        BigDecimal remaining = budget.getAmount().subtract(spent);
        
        return new BudgetResponse(
                budget.getId(),
                budget.getCategory().getName(),
                budget.getCategory().getId(),
                budget.getAmount(),
                spent,
                remaining,
                budget.getPeriod(),
                budget.getNotes()
        );
    }
}
