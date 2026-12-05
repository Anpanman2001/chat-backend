# chat-backend-java

聊天应用后端，由原 Node.js/Express/MySQL 项目重构而来。

技术栈：Java 21 + Spring Boot 3.5 + Maven 多模块 + PostgreSQL + Flyway + Spring Security + DDD 四层架构。

## 模块结构

```
chat-backend-java
├── chat-api             对外契约：请求/响应 DTO（com.chat.api.dto）
├── chat-common          技术基础设施库：异常体系、统一错误响应、JWT 工具
└── chat-server          主服务（可执行）
    └── src/main/java/com/chat/server
        ├── interfaces/       HTTP 入口，facade/{域}/XxxApi
        ├── application/      XxxApplicationService + XxxAssembler
        ├── domain/           领域实体、仓储端口、领域事件端口（零框架依赖）
        └── infrastructure/   JPA 适配器、Security、配置、Socket.IO 兼容层
```

依赖方向：`interfaces → application → domain ← infrastructure`，领域层不依赖任何框架实现。
跨域只能依赖 `chat-api` 契约与 `chat-common` 技术库，不直接依赖其他业务实现。

接口文档：启动后访问 `/swagger-ui.html`（OpenAPI JSON 在 `/v3/api-docs`）。
参数校验：DTO 使用 Jakarta Validation 注解，API 入口以 `@Validated` 触发。
校验失败由 `GlobalExceptionHandler` 统一返回 `{"error": "..."}`。

## 环境要求

- JDK 21（推荐 `E:\env\java`）
- Maven 3.9+
- PostgreSQL 14+

## 启动步骤

1. 创建数据库：

```sql
CREATE DATABASE chat_app;
```

2. 设置环境变量（可选，下方为默认值）：

| 变量 | 默认值 | 说明 |
| --- | --- | --- |
| `DB_URL` | `jdbc:postgresql://localhost:5432/chat_app` | PostgreSQL 连接串 |
| `DB_USER` | `postgres` | 数据库用户 |
| `DB_PASSWORD` | `postgres` | 数据库密码 |
| `SERVER_PORT` | `3000` | 服务端口，与原后端一致 |
| `JWT_SECRET` | `chat_app_secret_key_change_in_production_2026` | JWT 密钥，生产环境必须修改 |
| `JWT_EXPIRATION_DAYS` | `7` | Token 有效期（天） |
| `UPLOAD_DIR` | `./uploads` | 图片上传目录 |
| `SPRING_PROFILES_ACTIVE` | `local` | `local` / `dev` / `prod` |

3. 编译并运行：

```bash
mvn clean package
java -jar chat-server/target/chat-server-1.0.0.jar
```

开发模式：

```bash
mvn spring-boot:run -pl chat-server
```

Flyway 会在启动时自动执行 `db/migration/V1__init.sql` 建表并写入原有 3 条示例消息。JPA 使用 `ddl-auto: validate`，不会自动改表。

## 前端兼容性

API 路径、状态码、请求/响应字段与旧 Node.js 后端完全一致，Flutter 客户端无需修改：

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| POST | `/api/register` | 注册，201 |
| POST | `/api/login` | 登录，200 |
| GET | `/api/messages` | 历史消息（最近 100 条），200 |
| POST | `/api/messages` | 发送消息，201，并广播 `new_message` |
| POST | `/api/upload` | 上传图片（字段名 `image`） |
| GET | `/api/user/profile` | 当前用户资料 |
| PUT | `/api/user/nickname` | 修改昵称 |
| PUT | `/api/user/avatar` | 修改头像 |
| POST | `/api/game/score` | 提交分数，201 |
| GET | `/api/game/leaderboard` | 排行榜前 10 |
| GET | `/api/game/my-rank` | 我的排名 |
| GET | `/uploads/**` | 静态图片 |

错误响应统一为 `{"error": "..."}`；缺少 token 返回 401，token 无效返回 403，与旧后端行为一致。

`socket_io_client` 兼容性：服务在 `/socket.io` 提供 Engine.IO v4 长轮询端点，不支持 WebSocket 升级，客户端会保持 polling 传输并正常收到 `new_message` 事件。同时前端已有的 2 秒 HTTP 轮询作为兜底仍然有效。

## 从 MySQL 迁移数据

原库表结构在 `../chat-sql/init.sql`。可使用 PostgreSQL 的 `pgloader`，或按以下步骤手动迁移：

1. 从 MySQL 导出 CSV：

```bash
mysqldump -u root -p --tab=/tmp/export chat_app users messages game_scores
```

2. 在目标库执行 Flyway 建表后，通过 `COPY` 导入：

```sql
COPY users (id, username, password, nickname, avatar_url, created_at)
FROM '/tmp/export/users.txt' WITH (FORMAT csv, HEADER false, NULL '\\N');
```

3. 重置自增序列：

```sql
SELECT setval(pg_get_serial_sequence('users', 'id'), COALESCE(MAX(id), 1)) FROM users;
SELECT setval(pg_get_serial_sequence('messages', 'id'), COALESCE(MAX(id), 1)) FROM messages;
SELECT setval(pg_get_serial_sequence('game_scores', 'id'), COALESCE(MAX(id), 1)) FROM game_scores;
```

`bcryptjs` 生成的密码哈希可直接被 Spring Security 的 `BCryptPasswordEncoder` 校验，无需重置用户密码。

原 Node.js 项目 `../chat-backend` 保留作为对照与回滚，未做修改。
