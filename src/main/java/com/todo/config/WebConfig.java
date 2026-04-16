package com.todo.config;

import com.todo.entity.User;
import com.todo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * Web 配置类
 * 配置拦截器等 Web 相关组件
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {
    
    @Autowired
    private UserRepository userRepository;
    
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 添加用户拦截器，用于 REST API 的用户注入
        registry.addInterceptor(new UserInterceptor())
                .addPathPatterns("/api/**");
    }
    
    /**
     * 用户拦截器
     * 从 Session 中获取用户并设置到请求属性中
     */
    public class UserInterceptor implements org.springframework.web.servlet.HandlerInterceptor {
        
        @Override
        public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
            // 从 Session 获取用户 ID
            Integer userId = (Integer) request.getSession().getAttribute("userId");
            
            if (userId != null) {
                // 查询用户并设置到请求属性
                userRepository.findById(userId).ifPresent(user -> {
                    request.setAttribute("user", user);
                });
            }
            
            return true;
        }
    }
}
