package com.todo.service;

import com.todo.entity.Category;
import com.todo.entity.Todo;
import com.todo.entity.User;
import com.todo.repository.CategoryRepository;
import com.todo.repository.TodoRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class TodoService {
    
    private final TodoRepository todoRepository;
    private final CategoryRepository categoryRepository;

    public TodoService(TodoRepository todoRepository, CategoryRepository categoryRepository) {
        this.todoRepository = todoRepository;
        this.categoryRepository = categoryRepository;
    }

    public List<Todo> getAllTodos(User user) {
        return todoRepository.findByUserOrderByCreatedAtDesc(user);
    }

    public List<Todo> getTodosWithFilter(User user, String sortBy, String filterStatus, Long filterCategoryId) {
        Boolean completed = null;
        if (filterStatus != null && !filterStatus.isEmpty() && !filterStatus.equals("all")) {
            completed = filterStatus.equals("completed");
        }
        
        Long categoryId = filterCategoryId != null && filterCategoryId > 0 ? filterCategoryId : null;
        
        if (completed == null && categoryId == null) {
            return todoRepository.findByUserOrderByCreatedAtDesc(user);
        } else if (completed == null && categoryId != null) {
            return todoRepository.findByUserAndCategoryIdOrderByCreatedAtDesc(user, categoryId);
        } else if (completed != null && categoryId == null) {
            return todoRepository.findByUserAndCompletedOrderByCreatedAtDesc(user, completed);
        } else {
            return todoRepository.findByUserAndCompletedAndCategoryIdOrderByCreatedAtDesc(user, completed, categoryId);
        }
    }

    public Optional<Todo> getTodoById(Long id, User user) {
        return todoRepository.findByIdAndUser(id, user);
    }

    public Todo createTodo(String title, String description, User user, Long categoryId) {
        Todo todo = new Todo(title, description, user);
        
        if (categoryId != null && categoryId > 0) {
            categoryRepository.findByIdAndUser(categoryId, user)
                .ifPresent(todo::setCategory);
        }
        
        return todoRepository.save(todo);
    }

    public Optional<Todo> updateTodo(Long id, User user, String title, String description, Boolean completed, Long categoryId) {
        Optional<Todo> todoOpt = todoRepository.findByIdAndUser(id, user);
        
        if (todoOpt.isPresent()) {
            Todo todo = todoOpt.get();
            todo.setTitle(title);
            todo.setDescription(description);
            todo.setCompleted(completed);
            
            if (categoryId != null && categoryId > 0) {
                categoryRepository.findByIdAndUser(categoryId, user)
                    .ifPresent(todo::setCategory);
            } else {
                todo.setCategory(null);
            }
            
            return Optional.of(todoRepository.save(todo));
        }
        return Optional.empty();
    }

    public boolean toggleTodoStatus(Long id, User user) {
        Optional<Todo> todoOpt = todoRepository.findByIdAndUser(id, user);
        
        if (todoOpt.isPresent()) {
            Todo todo = todoOpt.get();
            todo.setCompleted(!todo.getCompleted());
            todoRepository.save(todo);
            return true;
        }
        return false;
    }

    public boolean deleteTodo(Long id, User user) {
        if (todoRepository.existsByIdAndUser(id, user)) {
            todoRepository.deleteByIdAndUser(id, user);
            return true;
        }
        return false;
    }
}
