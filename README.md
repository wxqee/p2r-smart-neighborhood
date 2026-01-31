# 智慧社区服务平台 (ID: 505)

> 一个基于原生 Java 技术栈构建的现代化社区管理系统。
> *Strictly follows the "Servlet + JDBC + Vue3" engineering standard.*

## 🛠 技术栈 (Tech Stack)
- **前端**: Vue 3 + Vite + TypeScript + Tailwind CSS (Glassmorphism Design)
- **后端**: Java Servlet + Tomcat 9 + plain JDBC (零 Spring 依赖)
- **数据库**: MySQL 8.0 (Dockerized)
- **安全**: BCrypt 哈希 + Jackson JSON 处理 + Token 鉴权

## ✅ 技术需求达成表 (Technical Compliance)
严格按照需求文档实现的组件对照表：

| 需求项 | 状态 | 实现位置/说明 |
| :--- | :--- | :--- |
| **Servlet** | ✅ | `LoginServlet`, `RegisterServlet` 等核心控制器 |
| **Filter** | ✅ | `CorsFilter` (处理跨域请求) |
| **Listener** | ✅ | `AppContextListener` (数据库驱动管理) |
| **JDBC** | ✅ | `DBUtil`, `UserDAO` (纯原生 SQL 封装) |
| **Vue3** | ✅ | 前端工程 (Vite 构建) + Tailwind V4 |
| **MySQL 8.0+** | ✅ | Docker 镜像 `mysql:8.0` |
| **Tomcat 9+** | ✅ | Docker 镜像 `tomcat:9-jdk17` |
| **Maven** | ✅ | 后端构建工具 `pom.xml` |
| **Git** | ✅ | 代码版本控制 (标准 `.gitignore`) |

## ✨ 功能特性 (Features)
### 1. 核心业务
- **社区公告**: 管理员发布紧急通知（如停水/停电），居民实时查看。
- **报修服务**: 居民提交维修工单，维修员接单处理，状态全流程流转。
- **用户体系**: 完善的 居民 / 物业 / 服务商 三角色权限隔离。

### 2. 交互体验
- **一键填表**: 登录页内置测试账号快速填充功能。
- **账号提示**: 鼠标悬停按钮即可查看测试密码。
- **中文本地化**: 全站 UI 及数据库种子数据完全汉化。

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
系统登录页已集成 **[一键填表]** 功能，点击按钮即可登录。

| 角色 | 用户名 | 密码 | 说明 |
| :--- | :--- | :--- | :--- |
| **管理员** | `admin` | `123456` | 权限：发布公告、管理报修 |
| **居民** | `resident1` | `123456` | 权限：查看公告、发起报修 |
| **维修员** | `provider1` | `123456` | 权限：接单、处理报修 |

### 🔑 注册邀请码
新用户注册特殊角色时验证码：
- **物业管理员**: `ADMIN2026`
- **服务商**: `SERVICE2026`
