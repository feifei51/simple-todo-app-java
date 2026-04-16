-- H2 数据库初始数据
-- 初始化管理员用户（用户名：admin，密码：admin）

-- 插入管理员用户（密码使用 BCrypt 加密，值为 admin）
INSERT INTO users (username, email, password, created_at, updated_at) VALUES 
('admin', 'admin@example.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EO', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 插入测试用户（用户名：testuser，密码：test123）
INSERT INTO users (username, email, password, created_at, updated_at) VALUES 
('testuser', 'test@example.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EO', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 为管理员用户创建默认分类
INSERT INTO categories (category_name, colour, user_id, created_at, updated_at) VALUES 
('工作', '#3B82F6', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('个人', '#10B981', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('学习', '#F59E0B', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('默认', '#E2E8F0', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 为测试用户创建默认分类
INSERT INTO categories (category_name, colour, user_id, created_at, updated_at) VALUES 
('默认', '#E2E8F0', 2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 为管理员用户插入示例待办事项
INSERT INTO todos (title, description, completed, user_id, category_id, created_at, updated_at) VALUES
('完成项目文档', '编写 Spring Boot 项目的技术文档', false, 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('学习 Spring Security', '深入了解 Spring Security 的安全机制', false, 1, 3, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('购买生活用品', '去超市买牛奶、面包和鸡蛋', false, 1, 2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('整理代码', '重构 Todo 项目的代码结构', true, 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('健身运动', '去健身房锻炼 1 小时', false, 1, 2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 为测试用户插入示例待办事项
INSERT INTO todos (title, description, completed, user_id, category_id, created_at, updated_at) VALUES
('测试待办事项', '这是一个测试用的待办事项', false, 2, 5, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
