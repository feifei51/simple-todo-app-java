package com.todo.config;

import com.todo.entity.Category;
import com.todo.entity.Todo;
import com.todo.entity.User;
import com.todo.repository.CategoryRepository;
import com.todo.repository.TodoRepository;
import com.todo.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initDatabase(UserRepository userRepository, 
                                   TodoRepository todoRepository,
                                   CategoryRepository categoryRepository) {
        return args -> {
            if (userRepository.count() == 0) {
                String salt = generateSalt();
                String hashedPassword = hashPassword("admin", salt);
                
                User adminUser = new User("admin", "admin@todo.com", hashedPassword, salt);
                adminUser = userRepository.save(adminUser);
                
                Category defaultCategory = new Category("Default", "#E2E8F0", adminUser);
                defaultCategory = categoryRepository.save(defaultCategory);
                
                Category workCategory = new Category("Work", "#3B82F6", adminUser);
                workCategory = categoryRepository.save(workCategory);
                
                Category personalCategory = new Category("Personal", "#10B981", adminUser);
                personalCategory = categoryRepository.save(personalCategory);
                
                Todo todo1 = new Todo("Complete Project", "Finish the todo application project", adminUser);
                todo1.setCategory(defaultCategory);
                todoRepository.save(todo1);
                
                Todo todo2 = new Todo("Buy Groceries", "Get milk, bread, and eggs", adminUser);
                todo2.setCompleted(false);
                todo2.setCategory(personalCategory);
                todoRepository.save(todo2);
                
                Todo todo3 = new Todo("Call Mom", "Weekly catch-up call", adminUser);
                todo3.setCompleted(true);
                todo3.setCategory(personalCategory);
                todoRepository.save(todo3);
                
                Todo todo4 = new Todo("Review Code", "Review pull requests for the team", adminUser);
                todo4.setCategory(workCategory);
                todoRepository.save(todo4);
                
                Todo todo5 = new Todo("Write Documentation", "Document the new API endpoints", adminUser);
                todo5.setCompleted(true);
                todo5.setCategory(workCategory);
                todoRepository.save(todo5);
                
                System.out.println("Database initialized with admin user (username: admin, password: admin)");
            }
        };
    }

    private String generateSalt() throws NoSuchAlgorithmException {
        SecureRandom sr = SecureRandom.getInstance("SHA1PRNG");
        byte[] salt = new byte[16];
        sr.nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }

    private String hashPassword(String password, String salt) throws NoSuchAlgorithmException {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        md.update(Base64.getDecoder().decode(salt));
        byte[] hashedPassword = md.digest(password.getBytes());
        return Base64.getEncoder().encodeToString(hashedPassword);
    }
}
