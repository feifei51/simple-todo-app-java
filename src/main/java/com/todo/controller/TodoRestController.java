package com.todo.controller;

import com.todo.entity.Todo;
import com.todo.entity.User;
import com.todo.service.TodoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 待办事项 REST API 控制器
 * 提供 RESTful 接口供外部调用
 */
@RestController
@RequestMapping("/api/todos")
public class TodoRestController {
    
    private final TodoService todoService;
    
    @Autowired
    public TodoRestController(TodoService todoService) {
        this.todoService = todoService;
    }
    
    /**
     * 获取所有待办事项
     * GET /api/todos
     */
    @GetMapping
    public ResponseEntity<List<Todo>> getAllTodos(@RequestAttribute("user") User user) {
        List<Todo> todos = todoService.getAllTodos(user);
        return ResponseEntity.ok(todos);
    }
    
    /**
     * 获取单个待办事项
     * GET /api/todos/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getTodoById(@PathVariable Integer id, 
                                         @RequestAttribute("user") User user) {
        return todoService.getTodoById(id, user)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    /**
     * 创建待办事项
     * POST /api/todos
     */
    @PostMapping
    public ResponseEntity<?> createTodo(@RequestBody Todo todo, 
                                        @RequestAttribute("user") User user) {
        try {
            todo.setUser(user);
            Todo createdTodo = todoService.createTodo(todo);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdTodo);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    /**
     * 更新待办事项
     * PUT /api/todos/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateTodo(@PathVariable Integer id, 
                                        @RequestBody Todo todoDetails,
                                        @RequestAttribute("user") User user) {
        try {
            Todo updatedTodo = todoService.updateTodo(id, todoDetails, user);
            return ResponseEntity.ok(updatedTodo);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    /**
     * 删除待办事项
     * DELETE /api/todos/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteTodo(@PathVariable Integer id,
                                        @RequestAttribute("user") User user) {
        try {
            todoService.deleteTodo(id, user);
            Map<String, String> response = new HashMap<>();
            response.put("message", "删除成功");
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    /**
     * 切换待办事项状态
     * PATCH /api/todos/{id}/toggle
     */
    @PatchMapping("/{id}/toggle")
    public ResponseEntity<?> toggleTodoStatus(@PathVariable Integer id,
                                              @RequestAttribute("user") User user) {
        try {
            Todo todo = todoService.toggleTodoStatus(id, user);
            return ResponseEntity.ok(todo);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}
