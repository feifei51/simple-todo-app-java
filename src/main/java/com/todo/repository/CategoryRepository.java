package com.todo.repository;

import com.todo.entity.Category;
import com.todo.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 分类数据访问层
 * 继承 JpaRepository，提供基础的 CRUD 操作
 */
@Repository
public interface CategoryRepository extends JpaRepository<Category, Integer> {
    
    /**
     * 根据用户查询所有分类
     * 对应原 CategoryDAO.getCategoriesByUser 方法
     */
    List<Category> findByUser(User user);
    
    /**
     * 根据 ID 和用户查询分类
     */
    Optional<Category> findByIdAndUser(Integer id, User user);
    
    /**
     * 根据用户和分类名称查询
     */
    Optional<Category> findByUserAndCategoryName(User user, String categoryName);
    
    /**
     * 检查用户是否已有该分类名称
     */
    boolean existsByUserAndCategoryName(User user, String categoryName);
}
