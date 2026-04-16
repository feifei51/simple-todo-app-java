package com.todo.repository;

import com.todo.entity.Todo;
import com.todo.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 待办事项数据访问层
 * 继承 JpaRepository，提供基础的 CRUD 操作
 */
@Repository
public interface TodoRepository extends JpaRepository<Todo, Integer> {
    
    /**
     * 根据用户查询所有待办事项
     * 对应原 TodoDAO.getAllTodos 方法
     */
    List<Todo> findByUser(User user);
    
    /**
     * 根据用户和完成状态查询待办事项
     */
    List<Todo> findByUserAndCompleted(User user, Boolean completed);
    
    /**
     * 根据用户查询待办事项并按创建时间降序排序
     */
    List<Todo> findByUserOrderByCreatedAtDesc(User user);
    
    /**
     * 根据用户查询待办事项并按创建时间升序排序
     */
    List<Todo> findByUserOrderByCreatedAtAsc(User user);
    
    /**
     * 根据用户查询待办事项并按标题排序
     */
    List<Todo> findByUserOrderByTitleAsc(User user);
    
    /**
     * 根据 ID 和用户查询单个待办事项
     * 对应原 TodoDAO.getTodoById 方法
     */
    Optional<Todo> findByIdAndUser(Integer id, User user);
    
    /**
     * 根据用户和分类查询待办事项
     */
    List<Todo> findByUserAndCategoryId(User user, Integer categoryId);
    
    /**
     * 根据用户、完成状态和分类查询待办事项
     * 支持高级筛选功能
     */
    @Query("SELECT t FROM Todo t WHERE t.user = :user " +
           "AND (:completed IS NULL OR t.completed = :completed) " +
           "AND (:categoryId IS NULL OR t.category.id = :categoryId) " +
           "ORDER BY t.createdAt DESC")
    List<Todo> findByUserWithFilters(@Param("user") User user, 
                                      @Param("completed") Boolean completed, 
                                      @Param("categoryId") Integer categoryId);
    
    /**
     * 统计用户的待办事项数量
     */
    long countByUser(User user);
    
    /**
     * 统计用户已完成的待办事项数量
     */
    long countByUserAndCompleted(User user, Boolean completed);
}
