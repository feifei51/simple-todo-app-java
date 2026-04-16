package com.todo.service;

import com.todo.entity.Category;
import com.todo.repository.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class CategoryService {

    @Autowired
    private CategoryRepository categoryRepository;

    public List<Category> findByUserId(Integer userId) {
        return categoryRepository.findByUserId(userId);
    }

    public Category findById(Integer id) {
        return categoryRepository.findById(id).orElse(null);
    }

    public Category create(Category category) {
        Optional<Category> existing = categoryRepository.findByUserIdAndCategoryName(
            category.getUserId(), category.getCategoryName());
        if (existing.isPresent()) {
            throw new RuntimeException("分类名称已存在");
        }
        return categoryRepository.save(category);
    }

    public Category update(Integer id, Category updatedCategory) {
        Optional<Category> existingOpt = categoryRepository.findById(id);
        if (!existingOpt.isPresent()) {
            throw new RuntimeException("分类不存在");
        }
        
        Category existing = existingOpt.get();
        
        if (updatedCategory.getCategoryName() != null && 
            !updatedCategory.getCategoryName().equals(existing.getCategoryName())) {
            Optional<Category> duplicate = categoryRepository.findByUserIdAndCategoryName(
                existing.getUserId(), updatedCategory.getCategoryName());
            if (duplicate.isPresent()) {
                throw new RuntimeException("分类名称已存在");
            }
            existing.setCategoryName(updatedCategory.getCategoryName());
        }
        
        if (updatedCategory.getColour() != null) {
            existing.setColour(updatedCategory.getColour());
        }
        
        return categoryRepository.save(existing);
    }

    @Transactional
    public void delete(Integer id) {
        if (!categoryRepository.existsById(id)) {
            throw new RuntimeException("分类不存在");
        }
        categoryRepository.deleteById(id);
    }

    @Transactional
    public void deleteByUserId(Integer userId) {
        categoryRepository.deleteByUserId(userId);
    }

    public Category createDefaultCategory(Integer userId) {
        Category defaultCategory = new Category("Default", "#E2E8F0", userId);
        return categoryRepository.save(defaultCategory);
    }

    public boolean isOwner(Integer categoryId, Integer userId) {
        Category category = findById(categoryId);
        return category != null && category.getUserId().equals(userId);
    }
}
