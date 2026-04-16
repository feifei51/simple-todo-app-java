package com.todo.service;

import com.todo.entity.Category;
import com.todo.entity.User;
import com.todo.repository.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * 分类业务逻辑层
 * 对应原项目的 Category 相关逻辑，保留原有业务逻辑
 */
@Service
@Transactional
public class CategoryService {
    
    private final CategoryRepository categoryRepository;
    
    @Autowired
    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }
    
    /**
     * 获取用户的所有分类
     * 对应原 CategoryDAO.getCategoriesByUser 方法
     */
    public List<Category> getCategoriesByUser(User user) {
        return categoryRepository.findByUser(user);
    }
    
    /**
     * 根据 ID 和用户获取分类
     */
    public Optional<Category> getCategoryById(Integer id, User user) {
        return categoryRepository.findByIdAndUser(id, user);
    }
    
    /**
     * 创建分类
     */
    public Category createCategory(Category category) {
        // 检查分类名称是否已存在
        if (categoryRepository.existsByUserAndCategoryName(category.getUser(), category.getCategoryName())) {
            throw new RuntimeException("该分类名称已存在");
        }
        
        // 默认颜色
        if (category.getColour() == null || category.getColour().trim().isEmpty()) {
            category.setColour("#E2E8F0");
        }
        
        return categoryRepository.save(category);
    }
    
    /**
     * 更新分类
     */
    public Category updateCategory(Integer id, Category categoryDetails, User user) {
        Category category = categoryRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new RuntimeException("分类不存在"));
        
        // 更新分类名称
        if (categoryDetails.getCategoryName() != null && !categoryDetails.getCategoryName().trim().isEmpty()) {
            // 检查新名称是否与其他分类冲突
            if (!category.getCategoryName().equals(categoryDetails.getCategoryName()) &&
                categoryRepository.existsByUserAndCategoryName(user, categoryDetails.getCategoryName())) {
                throw new RuntimeException("该分类名称已存在");
            }
            category.setCategoryName(categoryDetails.getCategoryName());
        }
        
        // 更新颜色
        if (categoryDetails.getColour() != null && !categoryDetails.getColour().trim().isEmpty()) {
            category.setColour(categoryDetails.getColour());
        }
        
        return categoryRepository.save(category);
    }
    
    /**
     * 删除分类
     */
    public void deleteCategory(Integer id, User user) {
        Category category = categoryRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new RuntimeException("分类不存在"));
        
        categoryRepository.delete(category);
    }
    
    /**
     * 为用户创建默认分类
     */
    public Category createDefaultCategory(User user) {
        Category defaultCategory = new Category();
        defaultCategory.setCategoryName("默认");
        defaultCategory.setColour("#E2E8F0");
        defaultCategory.setUser(user);
        
        return categoryRepository.save(defaultCategory);
    }
}
