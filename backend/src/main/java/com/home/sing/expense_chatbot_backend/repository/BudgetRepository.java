package com.home.sing.expense_chatbot_backend.repository;

import com.home.sing.expense_chatbot_backend.model.Budget;
import com.home.sing.expense_chatbot_backend.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

@Repository
public interface BudgetRepository extends JpaRepository<Budget, Long> {
    
    // Find budget for a specific category and period
    Optional<Budget> findByCategoryAndPeriod(Category category, YearMonth period);
    
    // Find all budgets for a specific period (e.g., January 2026)
    List<Budget> findByPeriod(YearMonth period);
    
    // Find all budgets for a category (across all periods)
    List<Budget> findByCategory(Category category);
    
    // Check if budget exists for category and period
    boolean existsByCategoryAndPeriod(Category category, YearMonth period);
}
