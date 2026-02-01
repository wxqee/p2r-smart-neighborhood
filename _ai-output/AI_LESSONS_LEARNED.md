# AI_LESSONS_LEARNED

## 1. 环境避坑 (Environment Pitfalls)

### 🔴 MySQL 8.0 中文乱码陷阱
*   **现象**: 尽管 MySQL 8.0 默认是 utf8mb4，但在 Docker 容器化环境下，若不显式指定 JDBC 连接参数 `characterEncoding=utf8` 和 `useUnicode=true`，结合某些精简版 OS 容器，极易出现中文存入变问号 (`?`) 的情况。
*   **对策**: 务必在 `docker-compose.yml` 的 db command 中强制加上 `--character-set-server=utf8mb4 --collation-server=utf8mb4_unicode_ci`，且在 JDBC URL 中显式声明字符集。

### 🔴 Java Servlet 热更新痛点
*   **现象**: 传统的 Tomcat 容器部署 WAR 包模式与 Docker 的 `volumes` 挂载源码模式存在冲突。Java 是编译型语言，修改 `.java` 源码无法像 Node.js 那样直接触发容器内热更新。
*   **对策**: 在无 Spring Boot DevTools 的原生 Servlet 环境下，最稳妥的开发流是：`修改代码` -> `docker compose up -d --build backend`。不要尝试挂载 `.class` 文件，容易造成版本不一致。

## 2. 逻辑资产 (Logic Assets)

### 💎 "Base + Extension" 表结构设计
*   **场景**: 多角色系统（居民、管理员、维修员）各自拥有完全不同的属性字段（如工号 vs 房号）。
*   **代码**: `UserDAO.java` 中的事务写入逻辑。
*   **复用点**: 
    1.  `sys_user` 存储公共鉴权信息 (username, password, role)。
    2.  `sys_user_{role}` 存储独有业务信息。
    3.  **关键**: 注册时开启 JDBC 事务 (`conn.setAutoCommit(false)`)，先插主表获 ID，再插扩展表，失败则回滚。这比一张大宽表 (`sys_user` 包含所有字段且允许 null) 要严谨得多。

### 💎 角色驱动的动态表单校验
*   **场景**: `Duplicate entry` 错误。由于 Admin 表的 `employee_id` 是 Unique 索引，若前端未校验，多次提交空字符串会导致数据库唯一性冲突。
*   **代码**: `Register.vue` 中的 `validate()` 函数。
*   **复用点**: 使用 `switch(role)` 或 `if-else` block 针对性地 switch `v-if` 的字段可见性，**并同时 switch 校验逻辑**。不仅仅是 UI 隐藏，逻辑也要“隐藏”。

## 3. AI 启发建议 (AI Inspiration)

### 💡 针对 "Native Java" 的 Prompt 优化
当用户要求 "No Spring" (纯 Servlet) 时，AI 应自动联想到并主动实现以下基础设施，否则项目跑不起来：
1.  **CorsFilter**: 必须手动实现一个 `javax.servlet.Filter` 处理 `OPTIONS` 预检和 CORS 头，Tomcat 默认不带这个。
2.  **Jackson Config**: 必须配置 `ObjectMapper`，否则 Servlet 只能输出字符串，无法自动序列化 POJO。

### 💡 访客体验陷阱
在设计“需登录”系统时，往往容易忽略 **"未登录状态下的首页体验"**。
*   **教训**: 本项目中初期 `/announcements` 路由公开，但 Header 上没有登录按钮，导致访客进入后“回不去”登录页。
*   **建议**: 在初始化路由和 Header 组件时，永远预留 `v-else` 的 Login 入口。
