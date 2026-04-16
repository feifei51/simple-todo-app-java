package com.todo.controller;

import com.todo.entity.Category;
import com.todo.entity.Todo;
import com.todo.entity.User;
import com.todo.service.CategoryService;
import com.todo.service.TodoService;
import javax.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.List;
import java.util.Optional;

@Controller
public class TodoController {
    
    private final TodoService todoService;
    private final CategoryService categoryService;

    public TodoController(TodoService todoService, CategoryService categoryService) {
        this.todoService = todoService;
        this.categoryService = categoryService;
    }

    @GetMapping("/todos")
    public String listTodos(HttpSession session, Model model,
                           @RequestParam(required = false) String sort,
                           @RequestParam(required = false) String status,
                           @RequestParam(required = false) Long category) {
        
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }
        
        List<Todo> todos = todoService.getTodosWithFilter(user, sort, status, category);
        List<Category> categories = categoryService.getAllCategories(user);
        
        model.addAttribute("todos", todos);
        model.addAttribute("categories", categories);
        model.addAttribute("currentSort", sort != null ? sort : "date_desc");
        model.addAttribute("currentStatus", status != null ? status : "all");
        model.addAttribute("currentCategory", category != null ? category : 0L);
        
        return "list-todo";
    }

    @GetMapping("/add-todo")
    public String addTodoPage(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }
        
        List<Category> categories = categoryService.getAllCategories(user);
        model.addAttribute("categories", categories);
        return "add-todo";
    }

    @PostMapping("/add-todo")
    public String addTodo(@RequestParam String title,
                          @RequestParam(required = false) String description,
                          @RequestParam(required = false) Long categoryId,
                          HttpSession session,
                          RedirectAttributes redirectAttributes) {
        
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }
        
        if (title == null || title.trim().isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Title is required");
            return "redirect:/add-todo";
        }
        
        todoService.createTodo(title.trim(), description, user, categoryId);
        return "redirect:/todos";
    }

    @GetMapping("/edit-todo")
    public String editTodoPage(@RequestParam Long id, HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }
        
        Optional<Todo> todoOpt = todoService.getTodoById(id, user);
        if (!todoOpt.isPresent()) {
            return "redirect:/todos";
        }
        
        List<Category> categories = categoryService.getAllCategories(user);
        model.addAttribute("todo", todoOpt.get());
        model.addAttribute("categories", categories);
        return "edit-todo";
    }

    @PostMapping("/edit-todo")
    public String editTodo(@RequestParam Long id,
                           @RequestParam String title,
                           @RequestParam(required = false) String description,
                           @RequestParam(required = false) Boolean completed,
                           @RequestParam(required = false) Long categoryId,
                           HttpSession session,
                           RedirectAttributes redirectAttributes) {
        
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }
        
        if (title == null || title.trim().isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Title is required");
            return "redirect:/edit-todo?id=" + id;
        }
        
        todoService.updateTodo(id, user, title.trim(), description, completed != null ? completed : false, categoryId);
        return "redirect:/todos";
    }

    @GetMapping("/delete-todo")
    public String deleteTodo(@RequestParam Long id, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }
        
        todoService.deleteTodo(id, user);
        return "redirect:/todos";
    }

    @GetMapping("/toggle-todo")
    public String toggleTodo(@RequestParam Long id, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }
        
        todoService.toggleTodoStatus(id, user);
        return "redirect:/todos";
    }

    @GetMapping("/categories")
    public String listCategories(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }
        
        List<Category> categories = categoryService.getAllCategories(user);
        model.addAttribute("categories", categories);
        return "manage-categories";
    }

    @PostMapping("/add-category")
    public String addCategory(@RequestParam String categoryName,
                              @RequestParam String colour,
                              HttpSession session,
                              RedirectAttributes redirectAttributes) {
        
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }
        
        if (categoryName == null || categoryName.trim().isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Category name is required");
            return "redirect:/categories";
        }
        
        categoryService.createCategory(categoryName.trim(), colour, user);
        return "redirect:/categories";
    }

    @GetMapping("/delete-category")
    public String deleteCategory(@RequestParam Long id, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }
        
        categoryService.deleteCategory(id, user);
        return "redirect:/categories";
    }
}
