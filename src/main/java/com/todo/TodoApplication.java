package com.todo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class TodoApplication {

    public static void main(String[] args) {
        SpringApplication.run(TodoApplication.class, args);
        System.out.println("========================================");
        System.out.println("  Todo Application 启动成功！");
        System.out.println("========================================");
        System.out.println("  API 地址: http://localhost:8080/api/todos");
        System.out.println("  H2 控制台: http://localhost:8080/h2-console");
        System.out.println("  JDBC URL: jdbc:h2:file:./data/todb");
        System.out.println("  用户名: sa");
        System.out.println("  密码: (空)");
        System.out.println("========================================");
    }
}
