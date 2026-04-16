# Simple Todo App - Spring Boot 重构版

基于 Spring Boot 框架重构的待办事项管理应用，使用 H2 嵌入式数据库，提供 Web 界面和 RESTful API。

## 技术栈

- **框架**: Spring Boot 3.2.0
- **数据库**: H2 嵌入式数据库（文件模式，数据持久化）
- **持久层**: Spring Data JPA
- **安全**: Spring Security + Session 认证
- **模板引擎**: Thymeleaf
- **构建工具**: Maven
- **JDK 版本**: 17+

## 项目结构

```
simple-todo-app-java/
├── pom.xml                          # Maven 配置文件
├── src/
│   └── main/
│       ├── java/
│       │   └── com/todo/
│       │       ├── TodoApplication.java           # 启动类
│       │       ├── config/                        # 配置类
│       │       │   ├── SecurityConfig.java        # 安全配置
│       │       │   ├── WebConfig.java             # Web 配置
│       │       │   └── DataInitializer.java       # 数据初始化
│       │       ├── controller/                    # 控制器层
│       │       │   ├── AuthController.java        # 认证控制器
│       │       │   ├── TodoController.java        # 待办事项页面控制器
│       │       │   ├── CategoryController.java    # 分类控制器
│       │       │   └── TodoRestController.java    # REST API 控制器
│       │       ├── entity/                        # 实体类
│       │       │   ├── User.java                  # 用户实体
│       │       │   ├── Todo.java                  # 待办事项实体
│       │       │   └── Category.java              # 分类实体
│       │       ├── repository/                    # 数据访问层
│       │       │   ├── UserRepository.java
│       │       │   ├── TodoRepository.java
│       │       │   └── CategoryRepository.java
│       │       └── service/                       # 业务逻辑层
│       │           ├── UserService.java
│       │           ├── TodoService.java
│       │           └── CategoryService.java
│       └── resources/
│           ├── application.yml      # 应用配置
│           ├── data.sql             # 初始数据
│           └── templates/           # HTML 模板
│               ├── login.html
│               ├── register.html
│               ├── list-todo.html
│               ├── add-todo.html
│               ├── edit-todo.html
│               └── manage-categories.html
└── data/                            # H2 数据库文件存储目录
```

## 快速开始

### 1. 环境要求

- JDK 17 或更高版本
- Maven 3.6+

### 2. 启动项目

```bash
# 使用 Maven 启动
mvn spring-boot:run

# 或使用 Maven Wrapper
./mvnw spring-boot:run
```

### 3. 访问应用

启动成功后，打开浏览器访问：

- **登录页面**: http://localhost:8080/login
- **H2 控制台**: http://localhost:8080/h2-console

### 4. 默认账户

| 用户名 | 密码 | 说明 |
|--------|------|------|
| admin | admin | 管理员账户 |
| testuser | test123 | 测试账户 |

## H2 数据库控制台

访问地址: http://localhost:8080/h2-console

连接配置：
- **JDBC URL**: `jdbc:h2:file:./data/todo_db`
- **用户名**: `admin`
- **密码**: `admin`

## RESTful API 接口

### 待办事项接口

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/todos` | 获取所有待办事项 |
| GET | `/api/todos/{id}` | 获取单个待办事项 |
| POST | `/api/todos` | 创建待办事项 |
| PUT | `/api/todos/{id}` | 更新待办事项 |
| DELETE | `/api/todos/{id}` | 删除待办事项 |
| PATCH | `/api/todos/{id}/toggle` | 切换完成状态 |

### 接口测试示例

#### 1. 获取所有待办事项

```bash
curl -X GET http://localhost:8080/api/todos \
  -H "Content-Type: application/json" \
  -b "JSESSIONID=你的SessionID"
```

#### 2. 创建待办事项

```bash
curl -X POST http://localhost:8080/api/todos \
  -H "Content-Type: application/json" \
  -b "JSESSIONID=你的SessionID" \
  -d '{
    "title": "学习 Spring Boot",
    "description": "深入学习 Spring Boot 框架",
    "completed": false
  }'
```

#### 3. 更新待办事项

```bash
curl -X PUT http://localhost:8080/api/todos/1 \
  -H "Content-Type: application/json" \
  -b "JSESSIONID=你的SessionID" \
  -d '{
    "title": "学习 Spring Boot",
    "description": "已更新描述",
    "completed": true
  }'
```

#### 4. 删除待办事项

```bash
curl -X DELETE http://localhost:8080/api/todos/1 \
  -b "JSESSIONID=你的SessionID"
```

#### 5. 切换完成状态

```bash
curl -X PATCH http://localhost:8080/api/todos/1/toggle \
  -b "JSESSIONID=你的SessionID"
```

## Web 页面功能

### 1. 登录/注册
- 用户登录和注册功能
- Session 会话管理

### 2. 待办事项管理
- 查看待办事项列表
- 创建新的待办事项
- 编辑待办事项
- 删除待办事项
- 标记完成/未完成
- 按分类筛选
- 按状态筛选
- 排序功能

### 3. 分类管理
- 创建自定义分类
- 为分类设置颜色
- 编辑分类
- 删除分类

## 与原项目的对应关系

| 原项目 | 重构后 | 说明 |
|--------|--------|------|
| Servlet (LoginServlet, ListTodoServlet 等) | Controller 类 | 改为 Spring MVC 控制器 |
| JSP 页面 | Thymeleaf HTML 模板 | 现代模板引擎 |
| MySQL 数据库 | H2 嵌入式数据库 | 零配置，开箱即用 |
| JDBC + DAO 类 | Spring Data JPA | 简化数据访问代码 |
| 手动 SQL | JPA 注解 | 自动生成表结构 |
| Web.xml 配置 | Java 配置类 | Spring Boot 自动配置 |

## 核心逻辑保留

重构过程中完全保留了原项目的核心业务逻辑：

1. **用户认证**: 用户名密码验证，Session 管理
2. **待办事项 CRUD**: 创建、查询、更新、删除
3. **分类管理**: 创建、编辑、删除分类
4. **数据关联**: 用户-待办事项-分类的关联关系
5. **权限控制**: 用户只能访问自己的数据

## 配置文件说明

### application.yml

```yaml
spring:
  datasource:
    url: jdbc:h2:file:./data/todo_db  # H2 文件模式，数据持久化
    username: admin
    password: admin
  
  jpa:
    hibernate:
      ddl-auto: update  # 自动更新表结构
    show-sql: true      # 显示 SQL 语句
  
  h2:
    console:
      enabled: true
      path: /h2-console  # H2 控制台路径

server:
  port: 8080
```

## 注意事项

1. **JDK 版本**: 确保使用 JDK 17 或更高版本
2. **端口占用**: 默认使用 8080 端口，如被占用请修改 `application.yml`
3. **数据存储**: H2 数据库文件存储在项目根目录的 `data/` 文件夹中
4. **首次启动**: 会自动创建 admin 和 testuser 用户

## 开发建议

1. **热部署**: 添加 Spring Boot DevTools 依赖实现热部署
2. **日志**: 查看控制台输出的 SQL 语句了解数据库操作
3. **调试**: 使用 H2 控制台查看和修改数据库数据
4. **扩展**: 可以轻松切换到 MySQL/PostgreSQL 等生产数据库

## 许可证

MIT License
