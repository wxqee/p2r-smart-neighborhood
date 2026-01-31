# 智慧社区服务平台 (ID: 505)

## 🛠 技术栈
- **前端**: Vue 3 + Vite + TypeScript + Tailwind CSS
- **后端**: Java Servlet + Tomcat 9 + plain JDBC (非 Spring)
- **数据库**: MySQL 8.0
- **安全**: BCrypt 哈希 + Jackson JSON 处理

## 🚀 启动指南
1. 确保已安装 Docker Desktop。
2. 在 `505` 目录下执行：
   ```bash
   docker compose up -d --build
   ```
3. 等待容器启动 (Backend 构建可能需要 1-2 分钟)。

## 🔗 服务地址
- **前端**: [http://localhost:30505](http://localhost:30505)
- **后端 API**: [http://localhost:40505](http://localhost:40505)
- **数据库**: `localhost:50505` (用户: `root` / 密码: `root`)

## 🧪 测试账号
为了方便验收，系统预置了以下账号 (密码均为 `123456`)：

| 角色 | 用户名 | 密码 | 说明 |
| :--- | :--- | :--- | :--- |
| **管理员** | `admin` | `123456` | 可发布公告、处理报修 |
| **居民** | `resident1` | `123456` | 可查看公告、提交报修 |

### 🔑 注册邀请码
新用户注册特殊角色时需要填写：
- **物业管理员**: `ADMIN2026`
- **服务商**: `SERVICE2026`
