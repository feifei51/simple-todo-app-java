package com.todo.service;

import com.todo.entity.Todo;
import com.todo.entity.User;
import com.todo.repository.TodoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * 待办事项业务逻辑层
 * 对应原项目的 TodoService，保留原有业务逻辑
 */
@Service
@Transactional
public class TodoService {
    
    private final TodoRepository todoRepository;
    
    @Autowired
    public TodoService(TodoRepository todoRepository) {
        this.todoRepository = todoRepository;
    }
    
    /**
     * 获取用户的所有待办事项
     * 对应原 TodoService.getAllTodos 方法
     */
    public List<Todo> getAllTodos(User user) {
        return todoRepository.findByUserOrderByCreatedAtDesc(user);
    }
    
    /**
     * 获取用户的所有待办事项（带筛选和排序）
     * 对应原 TodoService.getAllTodos(userId, sortBy, filterStatus, filterCategory) 方法
     */
    public List<Todo> getAllTodos(User user, String sortBy, String filterStatus, Integer filterCategory) {
        // 处理筛选条件
        Boolean completed = null;
        if ("completed".equals(filterStatus)) {
            completed = true;
        } else if ("active".equals(filterStatus)) {
            completed = false;
        }
        
        // 如果有筛选条件，使用筛选查询
        if (completed != null || filterCategory != null) {
            return todoRepository.findByUserWithFilters(user, completed, filterCategory);
        }
        
        // 根据排序条件返回结果
        if ("title".equals(sortBy)) {
            return todoRepository.findByUserOrderByTitleAsc(user);
        } else if ("oldest".equals(sortBy)) {
            return todoRepository.findByUserOrderByCreatedAtAsc(user);
        } else {
            // 默认按创建时间降序
            return todoRepository.findByUserOrderByCreatedAtDesc(user);
        }
    }
    
    /**
     * 根据 ID 和用户获取单个待办事项
     * 对应原 TodoService.getTodoById 方法
     */
    public Optional<Todo> getTodoById(Integer id, User user) {
        return todoRepository.findByIdAndUser(id, user);
    }
    
    /**
     * 创建待办事项
     * 对应原 TodoService.addTodo 方法
     */
    public Todo createTodo(Todo todo) {
        // 参数校验
        if (todo.getTitle() == null || todo.getTitle().trim().isEmpty()) {
            throw new RuntimeException("待办事项标题不能为空");
        }
        
        todo.setCompleted(false);
        return todoRepository.save(todo);
    }
    
    /**
     * 更新待办事项
     * 对应原 TodoService.updateTodo 方法
     */
    public Todo updateTodo(Integer id, Todo todoDetails, User user) {
        Todo todo = todoRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new RuntimeException("待办事项不存在"));
        
        // 更新字段
        if (todoDetails.getTitle() != null && !todoDetails.getTitle().trim().isEmpty()) {
            todo.setTitle(todoDetails.getTitle());
        }
        
        if (todoDetails.getDescription() != null) {
            todo.setDescription(todoDetails.getDescription());
        }
        
        if (todoDetails.getCompleted() != null) {
            todo.setCompleted(todoDetails.getCompleted());
        }
        
        if (todoDetails.getCategory() != null) {
            todo.setCategory(todoDetails.getCategory());
        }
        
        return todoRepository.save(todo);
    }
    
    /**
     * 切换待办事项完成状态
     */
    public Todo toggleTodoStatus(Integer id, User user) {
        Todo todo = todoRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new RuntimeException("待办事项不存在"));
        
        todo.setCompleted(!todo.getCompleted());
        return todoRepository.save(todo);
    }
    
    /**
     * 删除待办事项
     * 对应原 TodoService.deleteTodo 方法
     */
    public void deleteTodo(Integer id, User user) {
        Todo todo = todoRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new RuntimeException("待办事项不存在"));
        
        todoRepository.delete(todo);
    }
    
    /**
     * 统计用户的待办事项数量
     */
    public long countTodos(User user) {
        return todoRepository.countByUser(user);
    }
    
    /**
     * 统计用户已完成的待办事项数量
     */
    public long countCompletedTodos(User user) {
        return todoRepository.countByUserAndCompleted(user, true);
    }
}
