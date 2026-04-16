package com.todo.controller;

import com.todo.entity.Category;
import com.todo.entity.Todo;
import com.todo.entity.User;
import com.todo.service.CategoryService;
import com.todo.service.TodoService;
import com.todo.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api")
public class TodoRestController {
    
    private final TodoService todoService;
    private final CategoryService categoryService;
    private final UserService userService;

    public TodoRestController(TodoService todoService, CategoryService categoryService, UserService userService) {
        this.todoService = todoService;
        this.categoryService = categoryService;
        this.userService = userService;
    }

    @GetMapping("/todos")
    public ResponseEntity<List<Todo>> getAllTodos(@RequestParam Long userId) {
        Optional<User> userOpt = userService.getUserById(userId);
        if (!userOpt.isPresent()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(todoService.getAllTodos(userOpt.get()));
    }

    @GetMapping("/todos/{id}")
    public ResponseEntity<Todo> getTodoById(@PathVariable Long id, @RequestParam Long userId) {
        Optional<User> userOpt = userService.getUserById(userId);
        if (!userOpt.isPresent()) {
            return ResponseEntity.notFound().build();
        }
        
        Optional<Todo> todoOpt = todoService.getTodoById(id, userOpt.get());
        return todoOpt.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/todos")
    public ResponseEntity<Todo> createTodo(@RequestBody TodoRequest request) {
        Optional<User> userOpt = userService.getUserById(request.getUserId());
        if (!userOpt.isPresent()) {
            return ResponseEntity.notFound().build();
        }
        
        Todo todo = todoService.createTodo(
            request.getTitle(),
            request.getDescription(),
            userOpt.get(),
            request.getCategoryId()
        );
        return ResponseEntity.ok(todo);
    }

    @PutMapping("/todos/{id}")
    public ResponseEntity<Todo> updateTodo(@PathVariable Long id, @RequestBody TodoRequest request) {
        Optional<User> userOpt = userService.getUserById(request.getUserId());
        if (!userOpt.isPresent()) {
            return ResponseEntity.notFound().build();
        }
        
        Optional<Todo> todoOpt = todoService.updateTodo(
            id,
            userOpt.get(),
            request.getTitle(),
            request.getDescription(),
            request.getCompleted(),
            request.getCategoryId()
        );
        
        return todoOpt.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/todos/{id}")
    public ResponseEntity<Void> deleteTodo(@PathVariable Long id, @RequestParam Long userId) {
        Optional<User> userOpt = userService.getUserById(userId);
        if (!userOpt.isPresent()) {
            return ResponseEntity.notFound().build();
        }
        
        if (todoService.deleteTodo(id, userOpt.get())) {
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }

    @PatchMapping("/todos/{id}/toggle")
    public ResponseEntity<Void> toggleTodo(@PathVariable Long id, @RequestParam Long userId) {
        Optional<User> userOpt = userService.getUserById(userId);
        if (!userOpt.isPresent()) {
            return ResponseEntity.notFound().build();
        }
        
        if (todoService.toggleTodoStatus(id, userOpt.get())) {
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/categories")
    public ResponseEntity<List<Category>> getAllCategories(@RequestParam Long userId) {
        Optional<User> userOpt = userService.getUserById(userId);
        if (!userOpt.isPresent()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(categoryService.getAllCategories(userOpt.get()));
    }

    @PostMapping("/categories")
    public ResponseEntity<Category> createCategory(@RequestBody CategoryRequest request) {
        Optional<User> userOpt = userService.getUserById(request.getUserId());
        if (!userOpt.isPresent()) {
            return ResponseEntity.notFound().build();
        }
        
        Category category = categoryService.createCategory(
            request.getCategoryName(),
            request.getColour(),
            userOpt.get()
        );
        return ResponseEntity.ok(category);
    }

    @DeleteMapping("/categories/{id}")
    public ResponseEntity<Void> deleteCategory(@PathVariable Long id, @RequestParam Long userId) {
        Optional<User> userOpt = userService.getUserById(userId);
        if (!userOpt.isPresent()) {
            return ResponseEntity.notFound().build();
        }
        
        if (categoryService.deleteCategory(id, userOpt.get())) {
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }

    public static class TodoRequest {
        private String title;
        private String description;
        private Boolean completed;
        private Long categoryId;
        private Long userId;

        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public Boolean getCompleted() { return completed; }
        public void setCompleted(Boolean completed) { this.completed = completed; }
        public Long getCategoryId() { return categoryId; }
        public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
        public Long getUserId() { return userId; }
        public void setUserId(Long userId) { this.userId = userId; }
    }

    public static class CategoryRequest {
        private String categoryName;
        private String colour;
        private Long userId;

        public String getCategoryName() { return categoryName; }
        public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
        public String getColour() { return colour; }
        public void setColour(String colour) { this.colour = colour; }
        public Long getUserId() { return userId; }
        public void setUserId(Long userId) { this.userId = userId; }
    }
}
