package com.todo.config;

import com.todo.entity.User;
import com.todo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Optional;

/**
 * 自定义认证成功处理器
 * 登录成功后将用户信息存入 Session
 */
@Component
public class CustomAuthenticationSuccessHandler implements AuthenticationSuccessHandler {

    @Autowired
    private UserRepository userRepository;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {
        // 获取登录用户名
        String username = ((UserDetails) authentication.getPrincipal()).getUsername();

        // 查询用户实体
        Optional<User> userOpt = userRepository.findByUsername(username);

        if (userOpt.isPresent()) {
            // 将用户存入 Session
            HttpSession session = request.getSession();
            session.setAttribute("user", userOpt.get());
            session.setAttribute("userId", userOpt.get().getId());
        }

        // 重定向到待办事项列表
        response.sendRedirect("/todos");
    }
}
