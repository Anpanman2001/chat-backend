# chat-backend-java

聊天应用后端，由原 Node.js/Express/MySQL 项目重构而来。

技术栈：Java 21 + Spring Boot 3.5 + Spring Cloud Gateway + OpenFeign + Maven 多模块 + PostgreSQL + Flyway + Spring Security + DDD 四层架构。

## 模块结构（微服务）

```
chat-backend-java
├── chat-api             对外契约：DTO（com.chat.api.dto）+ Feign Client（com.chat.api.feign）
├── chat-common          技术基础设施库：异常体系、统一错误响应、JWT 工具
├── chat-gateway         :3000 统一入口，路由到各微服务（前端只连此端口）
├── chat-auth-service    :3001 认证服务：注册/登录 + 内部用户 API（持有 users 表，唯一开启 Flyway）
├── chat-user-service    :3002 用户服务：/api/user/*，Feign 调 auth
├── chat-message-service :3003 消息服务：消息 + Socket.IO，Feign 调 auth
├── chat-game-service    :3004 游戏服务：分数/排行，Feign 调 auth
└── chat-video-service   :3005 视频服务：Feed、播放计数、上传与静态播放
```

（旧 `chat-server/` 目录为拆分前的单体代码，已从 Maven 构建中移除，保留作历史对照，可安全删除。）

每个业务服务内部为 DDD 四层：`interfaces → application → domain ← infrastructure`，领域层不依赖框架实现。

**Feign 调用链**：`user` / `message` / `game` 服务通过 `com.chat.api.feign.UserFeignClient` 调用 `chat-auth-service` 的 `/internal/users/**`，查询昵称/头像或更新资料。调用失败时 message/game 服务回退到 JWT 中的用户名，不阻塞主流程。

**网关路由**（端口 3000 不变，前端无需修改）：

| 路径 | 目标服务 |
| --- | --- |
| `/api/register`、`/api/login`、`/internal/users/**` | chat-auth-service:3001 |
| `/api/user/**` | chat-user-service:3002 |
| `/api/messages`、`/api/upload`、`/socket.io`、`/uploads/**` | chat-message-service:3003 |
| `/api/game/**` | chat-game-service:3004 |
| `/api/videos/**`、`/videos/**` | chat-video-service:3005 |

跨域服务间调用的目标地址由 `AUTH_SERVICE_URL` 环境变量覆盖，默认 `http://localhost:3001`。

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
| `JWT_SECRET` | `chat_app_secret_key_change_in_production_2026` | JWT 密钥，各服务必须一致，生产环境必须修改 |
| `JWT_EXPIRATION_DAYS` | `7` | Token 有效期（天） |
| `UPLOAD_DIR` | `./uploads` | 图片上传目录（message 服务） |
| `SPRING_PROFILES_ACTIVE` | `local` | `local` / `dev` / `prod` |
| `AUTH_SERVICE_URL` | `http://localhost:3001` | Feign 调用认证服务的地址 |

3. 编译（各服务独立 jar）：

```bash
mvn clean package -DskipTests
```

4. 启动 6 个服务：打开 6 个 PowerShell 窗口，每个窗口先执行：

```powershell
Set-Location 'D:\WorkSpace\Flutter\chat\chat-backend-java'
```

再分别启动一个服务（每个命令会占住窗口，不要在同一窗口顺序执行）：

```powershell
E:\env\java\bin\java.exe -jar chat-auth-service\target\chat-auth-service-1.0.0.jar
E:\env\java\bin\java.exe -jar chat-user-service\target\chat-user-service-1.0.0.jar
E:\env\java\bin\java.exe -jar chat-message-service\target\chat-message-service-1.0.0.jar
E:\env\java\bin\java.exe -jar chat-game-service\target\chat-game-service-1.0.0.jar
E:\env\java\bin\java.exe -jar chat-video-service\target\chat-video-service-1.0.0.jar
E:\env\java\bin\java.exe -jar chat-gateway\target\chat-gateway-1.0.0.jar
```

> 不要直接用 PATH 里的 `java`。当前环境的 `PATH` 可能指向另一个 JDK，会出现命令瞬间返回提示符、服务实际没启动的情况。请统一使用 `E:\env\java\bin\java.exe`。正常启动约 12 秒后会输出 Spring Boot 日志和 `Started ...Application`，窗口保持不关闭即表示服务在运行。

前端仍只连网关 `http://localhost:3000`，无需改动。

开发模式可用 `mvn spring-boot:run -pl chat-auth-service` 等分别启动。

Flyway 仅在 auth 服务开启，启动时依次执行 `V1__init.sql`（建表与示例消息）、`V2__create_conversation_unread.sql`、`V3__create_videos.sql`（视频表与示例数据）、`V4__update_video_covers.sql`（本地封面）、`V5__fix_video_seed_text.sql`（修正示例文本编码）；其他服务 `ddl-auto: validate` 不建表。

## 服务状态自检

```powershell
Get-NetTCPConnection -State Listen |
  Where-Object { $_.LocalPort -ge 3000 -and $_.LocalPort -le 3005 } |
  Select-Object LocalPort, OwningProcess

Invoke-WebRequest http://localhost:3000/videos/covers/cover-1.png
```

预期 `3000–3005` 全部在监听，且网关静态封面返回 `200`。根路径返回 `401`（服务受 JWT 保护）或 `404`（未定义首页路由）属于正常现象；如果端口缺失，说明对应服务未启动或端口冲突。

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
| GET | `/api/messages/ai-summary` | 最近消息速览（AI 摘要占位实现） |
| GET | `/api/messages/sessions` | 会话列表与未读数 |
| POST | `/api/messages/sessions/{senderId}/read` | 标记某会话已读，204 |
| GET | `/api/game/stats` | 用户最高分与排名 |
| GET | `/api/welfare/tasks` | 福利任务列表 |
| GET | `/api/user/notifications` | 通知列表（当前为空实现） |
| GET | `/api/videos/feed?category=recommend` | 视频 Feed |
| GET | `/api/videos/{id}/play` | 播放信息并累加播放数 |
| POST | `/api/videos/upload` | multipart 上传视频（title/category/file，可选 cover 或 coverUrl；未提供封面时服务端自动抽取首帧） |

新增接口保持同样鉴权规则：除静态图片外均需 JWT；网关已把 `/api/messages/**`、`/api/welfare/**` 分别路由到消息服务和游戏服务。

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
