package com.todo.service;

import com.todo.entity.Todo;
import com.todo.repository.TodoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class TodoService {

    @Autowired
    private TodoRepository todoRepository;

    public List<Todo> findByUserId(Integer userId) {
        return todoRepository.findByUserIdOrderByCompletedAscIdDesc(userId);
    }

    public List<Todo> findByUserIdAndCompleted(Integer userId, boolean completed) {
        return todoRepository.findByUserIdAndCompleted(userId, completed);
    }

    public Todo findById(Long id) {
        return todoRepository.findById(id).orElse(null);
    }

    public Todo create(Todo todo) {
        if (todo.getTitle() == null || todo.getTitle().trim().isEmpty()) {
            throw new RuntimeException("待办标题不能为空");
        }
        if (todo.getTitle().length() > 100) {
            throw new RuntimeException("标题长度不能超过100个字符");
        }
        if (todo.getDescription() != null && todo.getDescription().length() > 500) {
            throw new RuntimeException("描述长度不能超过500个字符");
        }
        return todoRepository.save(todo);
    }

    public Todo update(Long id, Todo updatedTodo) {
        Optional<Todo> existingOpt = todoRepository.findById(id);
        if (!existingOpt.isPresent()) {
            throw new RuntimeException("待办事项不存在");
        }
        
        Todo existing = existingOpt.get();
        
        if (updatedTodo.getTitle() != null) {
            if (updatedTodo.getTitle().trim().isEmpty()) {
                throw new RuntimeException("待办标题不能为空");
            }
            if (updatedTodo.getTitle().length() > 100) {
                throw new RuntimeException("标题长度不能超过100个字符");
            }
            existing.setTitle(updatedTodo.getTitle());
        }
        
        if (updatedTodo.getDescription() != null) {
            if (updatedTodo.getDescription().length() > 500) {
                throw new RuntimeException("描述长度不能超过500个字符");
            }
            existing.setDescription(updatedTodo.getDescription());
        }
        
        existing.setCompleted(updatedTodo.isCompleted());
        
        if (updatedTodo.getCategoryId() != null) {
            existing.setCategoryId(updatedTodo.getCategoryId());
        }
        
        return todoRepository.save(existing);
    }

    public Todo toggleCompleted(Long id) {
        Optional<Todo> todoOpt = todoRepository.findById(id);
        if (!todoOpt.isPresent()) {
            throw new RuntimeException("待办事项不存在");
        }
        
        Todo todo = todoOpt.get();
        todo.setCompleted(!todo.isCompleted());
        return todoRepository.save(todo);
    }

    @Transactional
    public void delete(Long id) {
        if (!todoRepository.existsById(id)) {
            throw new RuntimeException("待办事项不存在");
        }
        todoRepository.deleteById(id);
    }

    @Transactional
    public void deleteByUserId(Integer userId) {
        todoRepository.deleteByUserId(userId);
    }

    public boolean isOwner(Long todoId, Integer userId) {
        Todo todo = findById(todoId);
        return todo != null && todo.getUserId().equals(userId);
    }
}
