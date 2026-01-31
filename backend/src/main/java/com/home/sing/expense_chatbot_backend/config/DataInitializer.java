package com.home.sing.expense_chatbot_backend.config;

import com.home.sing.expense_chatbot_backend.model.Category;
import com.home.sing.expense_chatbot_backend.repository.CategoryRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final CategoryRepository categoryRepository;

    public DataInitializer(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        // Check if categories already exist
        if (categoryRepository.count() == 0) {
            // Create default categories
            Category cat1 = new Category();
            cat1.setName("Food");
            cat1.setDescription("Food and dining expenses");
            categoryRepository.save(cat1);
            
            Category cat2 = new Category();
            cat2.setName("Transportation");
            cat2.setDescription("Travel and transport costs");
            categoryRepository.save(cat2);
            
            Category cat3 = new Category();
            cat3.setName("Entertainment");
            cat3.setDescription("Entertainment and leisure");
            categoryRepository.save(cat3);
            
            Category cat4 = new Category();
            cat4.setName("Utilities");
            cat4.setDescription("Bills and utilities");
            categoryRepository.save(cat4);
            
            Category cat5 = new Category();
            cat5.setName("Health");
            cat5.setDescription("Medical and health expenses");
            categoryRepository.save(cat5);
            
            System.out.println("✓ Categories initialized successfully");
        }
    }
}
