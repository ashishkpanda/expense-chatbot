package com.home.sing.expense_chatbot_backend.repository;

import com.home.sing.expense_chatbot_backend.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {
    
    // Find category by name
    Optional<Category> findByName(String name);
    
    // Check if category exists by name
    boolean existsByName(String name);
}
