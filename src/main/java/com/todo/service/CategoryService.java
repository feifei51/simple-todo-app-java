package com.todo.service;

import com.todo.entity.Category;
import com.todo.entity.User;
import com.todo.repository.CategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class CategoryService {
    
    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public List<Category> getAllCategories(User user) {
        return categoryRepository.findByUser(user);
    }

    public Optional<Category> getCategoryById(Long id, User user) {
        return categoryRepository.findByIdAndUser(id, user);
    }

    public Category createCategory(String categoryName, String colour, User user) {
        Category category = new Category(categoryName, colour, user);
        return categoryRepository.save(category);
    }

    public Optional<Category> updateCategory(Long id, User user, String categoryName, String colour) {
        Optional<Category> categoryOpt = categoryRepository.findByIdAndUser(id, user);
        
        if (categoryOpt.isPresent()) {
            Category category = categoryOpt.get();
            category.setCategoryName(categoryName);
            category.setColour(colour);
            return Optional.of(categoryRepository.save(category));
        }
        return Optional.empty();
    }

    public boolean deleteCategory(Long id, User user) {
        if (categoryRepository.existsByIdAndUser(id, user)) {
            categoryRepository.deleteByIdAndUser(id, user);
            return true;
        }
        return false;
    }
}
