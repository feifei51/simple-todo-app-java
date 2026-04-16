package com.todo.config;

import com.todo.entity.Category;
import com.todo.entity.Todo;
import com.todo.entity.User;
import com.todo.service.CategoryService;
import com.todo.service.TodoService;
import com.todo.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserService userService;

    @Autowired
    private TodoService todoService;

    @Autowired
    private CategoryService categoryService;

    @Override
    public void run(String... args) {
        if (!userService.existsByUsername("admin")) {
            System.out.println("正在初始化管理员账号...");
            
            User admin = userService.createUser("admin", "admin@todo.com", "admin");
            System.out.println("管理员账号创建成功: username=admin, password=admin");
            
            Category defaultCategory = categoryService.createDefaultCategory(admin.getId());
            System.out.println("默认分类创建成功");
            
            todoService.create(new Todo("欢迎使用Todo系统", "这是您的第一个待办事项", false, admin.getId(), defaultCategory.getId()));
            todoService.create(new Todo("完成项目重构", "将Servlet项目迁移到Spring Boot", true, admin.getId(), defaultCategory.getId()));
            todoService.create(new Todo("学习Spring Boot", "掌握Spring Boot核心概念", false, admin.getId(), defaultCategory.getId()));
            
            System.out.println("示例待办事项已创建");
        }
        
        System.out.println("数据初始化完成！");
    }
}
