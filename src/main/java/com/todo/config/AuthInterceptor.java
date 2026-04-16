package com.todo.config;

import javax.servlet.http.HttpSession;
import org.springframework.web.servlet.HandlerInterceptor;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

public class AuthInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        HttpSession session = request.getSession(false);
        
        String requestURI = request.getRequestURI();
        
        if (requestURI.startsWith("/h2-console") || 
            requestURI.startsWith("/api/") ||
            requestURI.equals("/login") ||
            requestURI.equals("/register") ||
            requestURI.equals("/favicon.ico") ||
            requestURI.startsWith("/css/") ||
            requestURI.startsWith("/js/") ||
            requestURI.startsWith("/images/")) {
            return true;
        }
        
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect("/login");
            return false;
        }
        
        return true;
    }
}
