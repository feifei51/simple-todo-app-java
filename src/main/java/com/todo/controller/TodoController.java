package com.todo.controller;

import com.todo.entity.Category;
import com.todo.entity.Todo;
import com.todo.entity.User;
import com.todo.service.CategoryService;
import com.todo.service.TodoService;
import javax.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

/**
 * 待办事项页面控制器
 * 处理待办事项的页面展示和表单提交
 */
@Controller
public class TodoController {
    
    private final TodoService todoService;
    private final CategoryService categoryService;
    
    @Autowired
    public TodoController(TodoService todoService, CategoryService categoryService) {
        this.todoService = todoService;
        this.categoryService = categoryService;
    }
    
    /**
     * 待办事项列表页面
     */
    @GetMapping("/todos")
    public String listTodos(HttpSession session, 
                           @RequestParam(required = false) String sortBy,
                           @RequestParam(required = false) String filterStatus,
                           @RequestParam(required = false) Integer filterCategory,
                           Model model) {
        User user = getUserFromSession(session);
        if (user == null) {
            return "redirect:/login";
        }
        
        List<Todo> todos = todoService.getAllTodos(user, sortBy, filterStatus, filterCategory);
        List<Category> categories = categoryService.getCategoriesByUser(user);
        
        // 统计数据
        long totalCount = todoService.countTodos(user);
        long completedCount = todoService.countCompletedTodos(user);
        long activeCount = totalCount - completedCount;
        
        model.addAttribute("todos", todos);
        model.addAttribute("categories", categories);
        model.addAttribute("totalCount", totalCount);
        model.addAttribute("completedCount", completedCount);
        model.addAttribute("activeCount", activeCount);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("filterStatus", filterStatus);
        model.addAttribute("filterCategory", filterCategory);
        
        return "list-todo";
    }
    
    /**
     * 添加待办事项页面
     */
    @GetMapping("/todos/add")
    public String addTodoPage(HttpSession session, Model model) {
        User user = getUserFromSession(session);
        if (user == null) {
            return "redirect:/login";
        }
        
        List<Category> categories = categoryService.getCategoriesByUser(user);
        model.addAttribute("categories", categories);
        
        return "add-todo";
    }
    
    /**
     * 处理添加待办事项
     */
    @PostMapping("/todos/add")
    public String addTodo(@RequestParam String title,
                          @RequestParam(required = false) String description,
                          @RequestParam(required = false) Integer categoryId,
                          HttpSession session,
                          Model model) {
        User user = getUserFromSession(session);
        if (user == null) {
            return "redirect:/login";
        }
        
        try {
            Todo todo = new Todo();
            todo.setTitle(title);
            todo.setDescription(description);
            todo.setUser(user);
            
            // 设置分类
            if (categoryId != null) {
                Optional<Category> categoryOpt = categoryService.getCategoryById(categoryId, user);
                categoryOpt.ifPresent(todo::setCategory);
            }
            
            todoService.createTodo(todo);
            return "redirect:/todos";
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            List<Category> categories = categoryService.getCategoriesByUser(user);
            model.addAttribute("categories", categories);
            return "add-todo";
        }
    }
    
    /**
     * 编辑待办事项页面
     */
    @GetMapping("/todos/edit/{id}")
    public String editTodoPage(@PathVariable Integer id, HttpSession session, Model model) {
        User user = getUserFromSession(session);
        if (user == null) {
            return "redirect:/login";
        }
        
        Optional<Todo> todoOpt = todoService.getTodoById(id, user);
        if (!todoOpt.isPresent()) {
            return "redirect:/todos";
        }
        
        List<Category> categories = categoryService.getCategoriesByUser(user);
        model.addAttribute("todo", todoOpt.get());
        model.addAttribute("categories", categories);
        
        return "edit-todo";
    }
    
    /**
     * 处理编辑待办事项
     */
    @PostMapping("/todos/edit/{id}")
    public String updateTodo(@PathVariable Integer id,
                             @RequestParam String title,
                             @RequestParam(required = false) String description,
                             @RequestParam(required = false) Boolean completed,
                             @RequestParam(required = false) Integer categoryId,
                             HttpSession session,
                             Model model) {
        User user = getUserFromSession(session);
        if (user == null) {
            return "redirect:/login";
        }
        
        try {
            Todo todoDetails = new Todo();
            todoDetails.setTitle(title);
            todoDetails.setDescription(description);
            todoDetails.setCompleted(completed);
            
            // 设置分类
            if (categoryId != null) {
                Optional<Category> categoryOpt = categoryService.getCategoryById(categoryId, user);
                categoryOpt.ifPresent(todoDetails::setCategory);
            }
            
            todoService.updateTodo(id, todoDetails, user);
            return "redirect:/todos";
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            Optional<Todo> todoOpt = todoService.getTodoById(id, user);
            model.addAttribute("todo", todoOpt.orElse(null));
            List<Category> categories = categoryService.getCategoriesByUser(user);
            model.addAttribute("categories", categories);
            return "edit-todo";
        }
    }
    
    /**
     * 删除待办事项
     */
    @GetMapping("/todos/delete/{id}")
    public String deleteTodo(@PathVariable Integer id, HttpSession session) {
        User user = getUserFromSession(session);
        if (user == null) {
            return "redirect:/login";
        }
        
        try {
            todoService.deleteTodo(id, user);
        } catch (RuntimeException e) {
            // 忽略错误，重定向到列表页
        }
        
        return "redirect:/todos";
    }
    
    /**
     * 切换待办事项状态
     */
    @GetMapping("/todos/toggle/{id}")
    public String toggleTodo(@PathVariable Integer id, HttpSession session) {
        User user = getUserFromSession(session);
        if (user == null) {
            return "redirect:/login";
        }
        
        try {
            todoService.toggleTodoStatus(id, user);
        } catch (RuntimeException e) {
            // 忽略错误
        }
        
        return "redirect:/todos";
    }
    
    /**
     * 从 Session 中获取当前用户
     */
    private User getUserFromSession(HttpSession session) {
        return (User) session.getAttribute("user");
    }
}
