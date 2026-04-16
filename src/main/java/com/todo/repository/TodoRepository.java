package com.todo.repository;

import com.todo.entity.Todo;
import com.todo.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface TodoRepository extends JpaRepository<Todo, Long> {
    
    List<Todo> findByUserOrderByCreatedAtDesc(User user);
    
    List<Todo> findByUserAndCompletedOrderByCreatedAtDesc(User user, Boolean completed);
    
    List<Todo> findByUserAndCategoryIdOrderByCreatedAtDesc(User user, Long categoryId);
    
    List<Todo> findByUserAndCompletedAndCategoryIdOrderByCreatedAtDesc(User user, Boolean completed, Long categoryId);
    
    Optional<Todo> findByIdAndUser(Long id, User user);
    
    boolean existsByIdAndUser(Long id, User user);
    
    void deleteByIdAndUser(Long id, User user);
}
