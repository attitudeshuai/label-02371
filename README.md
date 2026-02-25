# 酒店预订系统

## How to Run

### 使用 Docker Compose（推荐）

```bash
# 启动所有服务
docker-compose up --build -d

# 查看日志
docker-compose logs -f

# 停止服务
docker-compose down
```

### 本地开发

1. 启动 MySQL 数据库，执行 `backend/src/main/resources/schema.sql` 初始化数据

2. 启动后端：
```bash
cd backend
mvn spring-boot:run
```

3. 启动管理后台：
```bash
cd frontend-admin
npm install
npm run dev
```

4. 启动用户端：
```bash
cd frontend-user
npm install
npm run dev
```

## Services

| 服务 | 地址 | 说明 |
|------|------|------|
| 后端 API | http://localhost:8080 | Spring Boot 后端服务 |
| 管理后台 | http://localhost:8081 | 管理员管理界面 |
| 用户端 | http://localhost:8082 | 用户预订界面 |
| MySQL | localhost:3306 | 数据库服务 |

## 测试账号

| 角色 | 用户名 | 密码 | 说明 |
|------|--------|------|------|
| 管理员 | admin | 123456 | 超级管理员 |
| 管理员 | manager | 123456 | 运营管理员 |
| 普通用户 | zhangsan | 123456 | 测试用户1 |
| 普通用户 | lisi | 123456 | 测试用户2 |
| 普通用户 | wangwu | 123456 | 测试用户3 |
| 普通用户 | zhaoliu | 123456 | 测试用户4 |
| 普通用户 | sunqi | 123456 | 已禁用用户 |

## 题目内容

生成一个单体springboot的jdk21的酒店预订项目

---

## 项目介绍

这是一个基于 Spring Boot 3 + Vue 3 的酒店预订系统，包含管理后台和用户端两个前端应用。

### 技术栈

- 后端：Java 21 + Spring Boot 3 + MyBatis-Plus + MySQL 8.0
- 管理后台：Vue 3 + Vite + Element Plus + Pinia
- 用户端：Vue 3 + Vite + Pinia（自定义组件）

### 功能模块

- 用户认证：登录、注册、JWT 鉴权
- 用户管理：用户列表、状态管理（7条测试数据）
- 酒店管理：酒店 CRUD、上下架（7条测试数据）
- 房间管理：房间 CRUD、价格设置（15条测试数据）
- 预订管理：预订创建、状态流转、取消（8条测试数据）
- 操作日志：AOP 记录关键操作（8条测试数据）
