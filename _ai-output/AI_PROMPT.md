# 最终版 Prompt (Final Prompt): 智能社区服务平台 v1.0

## 1. 项目概况 (Project Overview)
构建一个**前后端分离**的智能社区服务平台 (Smart Community Service Platform)，核心功能为**多角色注册与登录**。
系统需严格遵循**安全优先**与**工程化**标准，拒绝玩具代码。

## 2. 核心技术栈 (Tech Stack)
### 后端 (Backend)
- **Language**: Java 17+ (推荐) 或 8+
- **Core**: Native Servlet, Filter, Listener (无 Spring)
- **Data Access**: JDBC (Pure)
- **JSON Processing**: **Jackson** (必须使用，严禁手动拼 JSON)
- **Build**: Maven
- **Server**: Tomcat 9+ (通过 Docker 部署)

### 前端 (Frontend)
- **Framework**: Vue 3 + Vite + TypeScript (推荐)
- **Styling**: Tailwind CSS (遵循 Team Rules)
- **Network**: Axios
- **UI Library**: PrimeVue 或 Element Plus

### 数据库 (Database)
- **Database**: MySQL 8.0+
- **Tool**: Navicat (User side)

## 3. 详细功能需求 (Functional Requirements)

### 3.1 角色与权限 (Roles & Permissions)
系统支持三种角色，注册逻辑如下：
1.  **居民 (Resident)**:
    - 开放注册。
    - 必填：用户名、密码、手机号。
2.  **物业管理员 (Property Admin)**:
    - **邀请制**：注册时必须填写正确的“邀请码” (Invite Code) 才能成为管理员。
    - 必填：用户名、密码、工号 (Employee ID)、邀请码。
3.  **服务商 (Service Provider)**:
    - **邀请制**：注册时必须填写正确的“邀请码”。
    - 必填：用户名、密码、服务类型 (Service Type)、邀请码。

### 3.2 认证与安全 (Authentication & Security)
- **密码安全**: 严禁明文存储。必须使用 **MD5 + Salt** 或 **BCrypt** 进行加密存储。
- **会话管理**: 使用 **Token (JWT)** 或 **Secure Session** 机制，确保前后端分离架构下的安全性。
- **JSON 通信**: 所有 API 请求/响应必须使用 `application/json`，后端统一使用 Jackson 处理。

## 4. 数据库设计 (Database Schema)
采用 **策略 C：主副表策略 (Base + Extension)** 以保证扩展性。
1.  **`sys_user` (主表)**:
    - `id` (PK), `username`, `password_hash`, `salt`, `role` (ENUM: RESIDENT, ADMIN, PROVIDER), `status`, `created_at`.
2.  **`sys_user_resident` (扩展表)**:
    - `user_id` (FK), `phone`, `room_number`.
3.  **`sys_user_admin` (扩展表)**:
    - `user_id` (FK), `employee_id`.
4.  **`sys_user_provider` (扩展表)**:
    - `user_id` (FK), `service_type`, `license_no`.

## 5. 工程化与交付标准 (Engineering Standards)
遵循 `_ai-rules` 核心规范：
- **Docker 容器化**：
    - 必须提供 `docker-compose.yml`，一键启动 MySQL + Backend (Tomcat) + Frontend (Nginx/Vite)。
    - **后端端口**: 40xxx (根据 ID 算法) -> 8080
    - **前端端口**: 30xxx (根据 ID 算法) -> 80/3000
    - **数据库**: 50xxx -> 3306
- **代码质量**:
    - 前端使用 `eslint` + `prettier`。
    - 后端严格分层 (Controller/Servlet -> Service -> DAO -> Entity)。
- **UI/UX**:
    - 拒绝原生 HTML 对话框 (alert)，使用 UI 库的 Toast/Message。
    - 界面需具备现代感（圆角、阴影、响应式）。

---
**[AI 指令]**: 请读取以上规范，开始初始化项目结构。
