package com.home.sing.expense_chatbot_backend.repository;

import com.home.sing.expense_chatbot_backend.model.Category;
import com.home.sing.expense_chatbot_backend.model.Expense;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface ExpenseRepository extends JpaRepository<Expense, Long> {
    
    // Find all expenses for a category
    List<Expense> findByCategory(Category category);
    
    // Find expenses by date range
    List<Expense> findByExpenseDateBetween(LocalDate startDate, LocalDate endDate);
    
    // Find expenses by category and date range
    List<Expense> findByCategoryAndExpenseDateBetween(Category category, LocalDate startDate, LocalDate endDate);
    
    // Get total expenses by category and date range
    @Query("SELECT SUM(e.amount) FROM Expense e WHERE e.category = :category AND e.expenseDate BETWEEN :startDate AND :endDate")
    BigDecimal getTotalByCategoryAndDateRange(
        @Param("category") Category category,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate
    );
    
    // Get total expenses in a date range (all categories)
    @Query("SELECT SUM(e.amount) FROM Expense e WHERE e.expenseDate BETWEEN :startDate AND :endDate")
    BigDecimal getTotalByDateRange(
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate
    );
    
    // Get expenses ordered by date descending (most recent first)
    List<Expense> findAllByOrderByExpenseDateDesc();
}
