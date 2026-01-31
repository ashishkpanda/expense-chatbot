package com.home.sing.expense_chatbot_backend.repository;

import com.home.sing.expense_chatbot_backend.model.SavingsGoal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface SavingsGoalRepository extends JpaRepository<SavingsGoal, Long> {
    
    // Find goals by status
    List<SavingsGoal> findByStatus(SavingsGoal.Status status);
    
    // Find active goals only
    default List<SavingsGoal> findActiveGoals() {
        return findByStatus(SavingsGoal.Status.ACTIVE);
    }
    
    // Get total target amount across all active goals
    @Query("SELECT SUM(g.targetAmount) FROM SavingsGoal g WHERE g.status = 'ACTIVE'")
    BigDecimal getTotalTargetAmountForActiveGoals();
    
    // Get total current amount for active goals
    @Query("SELECT SUM(g.currentAmount) FROM SavingsGoal g WHERE g.status = 'ACTIVE'")
    BigDecimal getTotalCurrentAmountForActiveGoals();
}
