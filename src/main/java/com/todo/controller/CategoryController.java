package com.todo.controller;

import com.todo.entity.Category;
import com.todo.entity.User;
import com.todo.service.CategoryService;
import javax.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

/**
 * 分类页面控制器
 * 处理分类管理的页面展示和表单提交
 */
@Controller
public class CategoryController {
    
    private final CategoryService categoryService;
    
    @Autowired
    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }
    
    /**
     * 分类管理页面
     */
    @GetMapping("/categories")
    public String listCategories(HttpSession session, Model model) {
        User user = getUserFromSession(session);
        if (user == null) {
            return "redirect:/login";
        }
        
        List<Category> categories = categoryService.getCategoriesByUser(user);
        model.addAttribute("categories", categories);
        
        return "manage-categories";
    }
    
    /**
     * 添加分类
     */
    @PostMapping("/categories/add")
    public String addCategory(@RequestParam String categoryName,
                              @RequestParam(required = false, defaultValue = "#E2E8F0") String colour,
                              HttpSession session,
                              Model model) {
        User user = getUserFromSession(session);
        if (user == null) {
            return "redirect:/login";
        }
        
        try {
            Category category = new Category();
            category.setCategoryName(categoryName);
            category.setColour(colour);
            category.setUser(user);
            
            categoryService.createCategory(category);
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
        }
        
        List<Category> categories = categoryService.getCategoriesByUser(user);
        model.addAttribute("categories", categories);
        
        return "manage-categories";
    }
    
    /**
     * 更新分类
     */
    @PostMapping("/categories/edit/{id}")
    public String updateCategory(@PathVariable Integer id,
                                 @RequestParam String categoryName,
                                 @RequestParam String colour,
                                 HttpSession session,
                                 Model model) {
        User user = getUserFromSession(session);
        if (user == null) {
            return "redirect:/login";
        }
        
        try {
            Category categoryDetails = new Category();
            categoryDetails.setCategoryName(categoryName);
            categoryDetails.setColour(colour);
            
            categoryService.updateCategory(id, categoryDetails, user);
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
        }
        
        List<Category> categories = categoryService.getCategoriesByUser(user);
        model.addAttribute("categories", categories);
        
        return "manage-categories";
    }
    
    /**
     * 删除分类
     */
    @GetMapping("/categories/delete/{id}")
    public String deleteCategory(@PathVariable Integer id, HttpSession session) {
        User user = getUserFromSession(session);
        if (user == null) {
            return "redirect:/login";
        }
        
        try {
            categoryService.deleteCategory(id, user);
        } catch (RuntimeException e) {
            // 忽略错误
        }
        
        return "redirect:/categories";
    }
    
    /**
     * 从 Session 中获取当前用户
     */
    private User getUserFromSession(HttpSession session) {
        return (User) session.getAttribute("user");
    }
}
