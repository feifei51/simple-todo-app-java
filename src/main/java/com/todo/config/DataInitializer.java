package com.todo.config;

import com.todo.entity.User;
import com.todo.service.CategoryService;
import com.todo.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * 数据初始化器
 * 应用启动时检查并创建默认数据
 */
@Component
public class DataInitializer implements CommandLineRunner {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private CategoryService categoryService;
    
    @Override
    public void run(String... args) {
        // 检查是否存在 admin 用户，如果不存在则创建
        if (!userService.existsByUsername("admin")) {
            createAdminUser();
        }
        
        // 检查是否存在 testuser 用户，如果不存在则创建
        if (!userService.existsByUsername("testuser")) {
            createTestUser();
        }
    }
    
    /**
     * 创建管理员用户
     */
    private void createAdminUser() {
        try {
            User admin = new User();
            admin.setUsername("admin");
            admin.setEmail("admin@example.com");
            admin.setPassword("admin");
            
            User savedAdmin = userService.register(admin);
            
            // 为管理员创建默认分类
            categoryService.createDefaultCategory(savedAdmin);
            
            System.out.println("✅ 管理员用户创建成功: admin / admin");
        } catch (Exception e) {
            System.err.println("❌ 创建管理员用户失败: " + e.getMessage());
        }
    }
    
    /**
     * 创建测试用户
     */
    private void createTestUser() {
        try {
            User testUser = new User();
            testUser.setUsername("testuser");
            testUser.setEmail("test@example.com");
            testUser.setPassword("test123");
            
            User savedUser = userService.register(testUser);
            
            // 为测试用户创建默认分类
            categoryService.createDefaultCategory(savedUser);
            
            System.out.println("✅ 测试用户创建成功: testuser / test123");
        } catch (Exception e) {
            System.err.println("❌ 创建测试用户失败: " + e.getMessage());
        }
    }
}
