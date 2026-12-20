# 校园跑腿代取平台 Docker 部署说明

本文说明如何使用 Docker Compose 一键部署 MySQL 8、Spring Boot 后端和由 Nginx 托管的 Vue 3 前端。部署后浏览器只需要访问 Nginx 暴露的一个端口，接口、图片与交互式接口文档都通过同源反向代理访问。

## 1. 部署架构

```text
浏览器
  │  http://localhost:8080（WEB_PORT 可修改）
  ▼
┌──────────────────────── Nginx 容器（80）────────────────────────┐
│  /、/hall、/order/** 等 → Vue 3 SPA 静态资源（index.html 回退）   │
│  /api/**              → backend:8080（保持完整路径）            │
│  /uploads/**          → backend:8080（图片资源）                │
│  /doc.html、/swagger-ui.html、/swagger-ui/**、/webjars/**、/v3/api-docs/** → 接口文档 │
└──────────────────────────────┬──────────────────────────────────┘
                               │ Docker 内部网络
                               ▼
┌──────────────────── Spring Boot 后端容器（8080）────────────────┐
│  数据源：mysql:3306/campus_runner                              │
│  图片：/app/upload ← 命名卷 backend_uploads                     │
│  定时任务、JWT、统一 Result 响应格式                           │
└──────────────────────────────┬──────────────────────────────────┘
                               │ JDBC
                               ▼
┌──────────────────── MySQL 8 容器（3306）────────────────────────┐
│  数据卷 mysql_data；首次创建时执行 sql/init.sql                │
└────────────────────────────────────────────────────────────────┘
```

默认只把 Nginx 的 `80` 端口映射到宿主机 `${WEB_PORT:-8080}`，MySQL 和后端不直接暴露到宿主机。接口清单、路径和统一响应格式与 [README 第九节](../README.md#九接口清单) 完全一致，前端请求统一使用相对路径 `/api/...`。

## 2. 相关文件

| 文件 | 作用 |
| --- | --- |
| `docker-compose.yml` | 编排 `mysql`、`backend`、`nginx` 三个服务及两个持久化卷 |
| `.env.example` | 部署环境变量示例；复制为 `.env` 后修改 |
| `backend/Dockerfile` | 多阶段构建：Maven + JDK 21 打包 → Temurin 21 JRE 运行 |
| `backend/.dockerignore` | 排除 `target/`、`upload/`、IDE 与环境文件 |
| `frontend/Dockerfile` | 多阶段构建：Node 22 构建 Vite 产物 → Nginx 1.27 托管 |
| `frontend/.dockerignore` | 排除 `node_modules/`、`dist/` 等 |
| `frontend/nginx.conf` | SPA 回退、`/api`、`/uploads` 与接口文档反向代理、上传大小限制 |
| `sql/init.sql` | MySQL 首次初始化脚本：建库、建表、预置账号和任务类型 |
| `docs/DEPLOYMENT.md` | 本文档 |

## 3. 环境要求

- Docker Engine 24+，或启用 WSL 2 的 Docker Desktop；需要 Compose v2（命令为 `docker compose`，不是旧版 `docker-compose`）；
- 建议至少 2GB 可用内存、2GB 磁盘空间；首次构建会下载 Maven、Node、Nginx 基础和 MySQL 镜像；
- 宿主机默认端口 `8080` 可用；如被占用，在 `.env` 中修改 `WEB_PORT`；
- 本机不需要安装 JDK、Maven、Node.js 或 MySQL，这些工具都在镜像构建/运行阶段使用。

验证 Docker Compose：

```bash
docker --version
docker compose version
```

## 4. 环境变量

在项目根目录执行：

```bash
cp .env.example .env
```

Windows PowerShell 可使用：

```powershell
Copy-Item .env.example .env
```

`backend/src/main/resources/application.yml` 已支持通过环境变量覆盖配置，Compose 会负责把 `.env` 中的值传入后端容器。常用变量如下：

| 变量 | 默认值（未配置 `.env` 时的回退值） | 说明 |
| --- | --- | --- |
| `WEB_PORT` | `8080` | Nginx 对外暴露的宿主机端口，浏览器访问 `http://localhost:${WEB_PORT}` |
| `MYSQL_ROOT_PASSWORD` | `campus_root_password` | MySQL root 密码；仅用于容器初始化、健康检查和运维 |
| `MYSQL_PASSWORD` | `campus_app_password` | 应用账号 `campus` 的密码；后端通过 `SPRING_DATASOURCE_PASSWORD` 使用 |
| `JWT_SECRET` | 演示用默认密钥 | JWT HS256 签名密钥，长度至少 32 字节；生产环境必须替换 |
| `APP_ORDER_AUTO_CANCEL_ENABLED` | `true` | 是否启用超时订单自动取消定时任务 |
| `APP_ORDER_AUTO_CANCEL_GRACE_MINUTES` | `30` | X：超过 `expect_time` 后等待多少分钟仍为 PENDING/ACCEPTED 才自动取消 |
| `APP_ORDER_AUTO_CANCEL_FIXED_DELAY_MS` | `60000` | 定时任务固定延迟（毫秒），`.env.example` 已提供，可按需调整 |
| `APP_ORDER_AUTO_CANCEL_INITIAL_DELAY_MS` | `30000` | 定时任务首次延迟（毫秒），`.env.example` 已提供，可按需调整 |

后端配置中的默认值用于本地开发；使用 Compose 部署时，至少应修改 `MYSQL_ROOT_PASSWORD`、`MYSQL_PASSWORD` 和 `JWT_SECRET`。`.env.example` 中的占位值用于提醒修改，复制后以 `.env` 为准。`.env` 已被 `.gitignore` 忽略，不会提交到 Git。

Compose 还会向后端注入以下固定配置，无需在 `.env` 中维护：

- `SPRING_DATASOURCE_URL=jdbc:mysql://mysql:3306/campus_runner?...`
- `SPRING_DATASOURCE_USERNAME=campus`
- `APP_UPLOAD_DIR=/app/upload`
- `TZ=Asia/Shanghai`

## 5. 快速开始

在项目根目录（`docker-compose.yml` 所在目录）执行：

```bash
# 1. 准备环境变量并修改敏感配置
cp .env.example .env

# 2. 构建镜像并后台启动 MySQL、后端、Nginx
docker compose up -d --build

# 3. 查看服务状态，等待 mysql 为 healthy、backend/nginx 为 running
docker compose ps

# 4. 查看后端和数据库日志（首次启动排查用）
docker compose logs -f backend
docker compose logs -f mysql
```

首次构建会下载基础镜像和依赖，耗时数分钟属于正常现象。启动完成后访问：

```text
http://localhost:8080
```

接口文档入口（通过同一 Nginx 端口）：

```text
Knife4j：    http://localhost:8080/doc.html
Swagger UI： http://localhost:8080/swagger-ui.html
OpenAPI JSON：http://localhost:8080/v3/api-docs
```

默认演示账号：

| 账号 | 密码 | 角色 |
| --- | --- | --- |
| `admin` | `admin123` | ADMIN |
| `student` | `student123` | USER |
| `runner01` | `runner123` | RUNNER（已认证） |

这些演示账号仅用于课程展示，生产环境请通过管理员后台维护账号并修改默认密码。

> 后端 Docker 镜像为了提高部署构建速度使用 `mvn -DskipTests` 打包；发布前请在本地或 CI 中执行 `mvn test`（当前 72 个测试全部通过）。

## 6. 启动验证

### 6.1 页面和接口

- 浏览器打开 `http://localhost:8080`，应显示任务大厅/登录页；
- 访问 `http://localhost:8080/api/user/info`，未登录时应返回 HTTP 401 和统一响应：

```json
{
  "code": 401,
  "message": "未登录或 token 缺失",
  "data": null
}
```

- 访问 `http://localhost:8080/uploads/...` 应能通过 Nginx 代理读取后端保存的图片；
- 访问 `http://localhost:8080/doc.html`（Knife4j）和 `http://localhost:8080/swagger-ui.html`（Swagger UI）应能打开交互式接口文档；`http://localhost:8080/v3/api-docs` 应返回 OpenAPI JSON；
- 文档中的登录接口可用于获取 token，再点击 **Authorize** 填入 token 调试受保护接口；
- 页面内 Axios 请求使用相对路径 `/api/...`，因同源访问不需要额外 CORS 配置。

### 6.2 查看后端日志

```bash
docker compose logs --tail=200 backend
```

后端看到 `Started CampusRunnerApplication` 后说明启动成功。若前端暂时返回 502，通常是后端仍在启动或 MySQL 初始化尚未完成，等待后重试并查看日志。

## 7. 数据卷与初始化

Compose 创建两个命名卷：

| 卷 | 挂载位置 | 说明 |
| --- | --- | --- |
| `mysql_data` | `/var/lib/mysql` | MySQL 数据；首次为空卷时由 MySQL 镜像执行 `sql/init.sql` |
| `backend_uploads` | `/app/upload` | 图片上传目录；由后端写入，Nginx 通过 `/uploads` 代理读取 |

注意事项：

- `sql/init.sql` 只在 `mysql_data` 为空时执行。已经初始化过数据卷后修改 `sql/init.sql` 不会自动生效；
- 开发环境需要彻底重置数据库和上传文件时，可执行 `docker compose down -v` 后重新启动。**该命令会删除数据库数据和上传文件，不可恢复**；
- 若需要保留数据升级表结构，请执行对应迁移 SQL。例如已有数据库需要补快递单/送达照片字段时：

```bash
docker compose exec -T mysql sh -c 'mysql -uroot -p"$MYSQL_ROOT_PASSWORD" campus_runner' \
  < sql/migration_20261215_order_photos.sql
```

  Windows PowerShell 不支持 `<` 重定向，可改用以下方式：

```powershell
Get-Content -Raw -Encoding UTF8 .\sql\migration_20261215_order_photos.sql |
  docker compose exec -T mysql sh -c 'mysql -uroot -p"$MYSQL_ROOT_PASSWORD"'
```

新增双方确认送达字段的迁移脚本执行方式相同（仅对尚未执行过该脚本的旧数据库执行一次）：

```bash
docker compose exec -T mysql sh -c 'mysql -uroot -p"$MYSQL_ROOT_PASSWORD" campus_runner' \
  < sql/migration_20261220_delivery_confirmation.sql
```

```powershell
Get-Content -Raw -Encoding UTF8 .\sql\migration_20261220_delivery_confirmation.sql |
  docker compose exec -T mysql sh -c 'mysql -uroot -p"$MYSQL_ROOT_PASSWORD"'
```

旧版逻辑注销字段（已注销标记、注销时间，随后会被 hard_delete 迁移移除）的迁移脚本执行方式相同（仅对尚未执行过的旧数据库执行一次）：

```bash
docker compose exec -T mysql sh -c 'mysql -uroot -p"$MYSQL_ROOT_PASSWORD" campus_runner' \
  < sql/migration_20261220_account_security.sql
```

```powershell
Get-Content -Raw -Encoding UTF8 .\sql\migration_20261220_account_security.sql |
  docker compose exec -T mysql sh -c 'mysql -uroot -p"$MYSQL_ROOT_PASSWORD"'
```

新增匿名评价标记字段的迁移脚本执行方式相同（仅对尚未执行过的旧数据库执行一次）：

```bash
docker compose exec -T mysql sh -c 'mysql -uroot -p"$MYSQL_ROOT_PASSWORD" campus_runner' \
  < sql/migration_20261220_anonymous_review.sql
```

```powershell
Get-Content -Raw -Encoding UTF8 .\sql\migration_20261220_anonymous_review.sql |
  docker compose exec -T mysql sh -c 'mysql -uroot -p"$MYSQL_ROOT_PASSWORD"'
```

新增“联系管理员”消息表的迁移脚本执行方式相同（仅对尚未执行过的旧数据库执行一次）：

```bash
docker compose exec -T mysql sh -c 'mysql -uroot -p"$MYSQL_ROOT_PASSWORD" campus_runner' \
  < sql/migration_20261220_admin_contact.sql
```

```powershell
Get-Content -Raw -Encoding UTF8 .\sql\migration_20261220_admin_contact.sql |
  docker compose exec -T mysql sh -c 'mysql -uroot -p"$MYSQL_ROOT_PASSWORD"'
```

完成前面的旧版注销字段迁移后，执行“注销改物理删除”迁移：清理旧版逻辑注销账号及其订单/评价/联系消息/轨迹引用，并移除 `deleted`、`deleted_at` 字段及约束。必须在 `migration_20261220_admin_contact.sql` 之后执行一次：

```bash
docker compose exec -T mysql sh -c 'mysql -uroot -p"$MYSQL_ROOT_PASSWORD" campus_runner' \
  < sql/migration_20261220_hard_delete_account.sql
```

```powershell
Get-Content -Raw -Encoding UTF8 .\sql\migration_20261220_hard_delete_account.sql |
  docker compose exec -T mysql sh -c 'mysql -uroot -p"$MYSQL_ROOT_PASSWORD"'
```

## 8. 常用运维命令

```bash
# 查看所有服务状态
docker compose ps

# 查看日志
docker compose logs -f
docker compose logs -f nginx

# 重启某个服务
docker compose restart backend
docker compose restart nginx

# 停止并删除容器（保留 mysql_data、backend_uploads 卷）
docker compose down

# 删除容器、网络和数据卷（会清空数据，谨慎使用）
docker compose down -v

# 重新构建并更新镜像
docker compose up -d --build
```

### 8.1 查看/操作数据库

```bash
# 进入 MySQL 交互终端（密码来自 .env 中的 MYSQL_ROOT_PASSWORD）
docker compose exec mysql sh -c 'mysql -uroot -p"$MYSQL_ROOT_PASSWORD" campus_runner'

# 备份数据库到宿主机文件
docker compose exec -T mysql sh -c 'MYSQL_PWD="$MYSQL_ROOT_PASSWORD" mysqldump -uroot campus_runner' > backup.sql
```

### 8.2 更新代码

```bash
git pull --ff-only
docker compose up -d --build
docker compose ps
```

后端镜像重新构建后，Nginx 的 `resolver` 会在短时间内重新解析 `backend` 服务名，不需要手动重建 Nginx。如果修改了 Nginx 配置或前端代码，`docker compose up -d --build nginx` 会重新构建 Nginx 镜像。

## 9. Nginx 代理说明

`frontend/nginx.conf` 的关键行为：

- `/`、`/hall`、`/order/123` 等前端路由使用 `try_files $uri $uri/ /index.html` 回退到单页应用入口；
- `/api/` 代理到 `http://backend:8080`，不重写路径，因此后端所有接口的路径和统一 `Result` 响应保持原样；
- `/uploads/` 代理到后端，用于展示上传的快递单、送达照片；
- `/doc.html`、`/webjars/`、`/swagger-ui.html`、`/swagger-ui/`、`/v3/api-docs` 代理到后端，保证 Knife4j、Swagger UI 与 OpenAPI JSON 在容器部署下同样可用；
- `client_max_body_size 10m` 比后端 multipart 上限宽松，后端仍以 5MB 单张图片、6MB 请求大小做业务校验；
- 静态哈希资源 `/assets/` 设置长期缓存；
- 使用 Docker Compose 内置 DNS `127.0.0.11` 动态解析后端服务名。

## 10. 常见问题

| 现象 | 排查与处理 |
| --- | --- |
| `docker compose up` 提示端口被占用 | 修改 `.env` 的 `WEB_PORT`，或停止占用 8080 的本地进程 |
| 浏览器访问返回 502 Bad Gateway | 后端尚未启动或连接 MySQL 失败；执行 `docker compose logs -f backend`、`docker compose logs -f mysql` |
| MySQL 一直 unhealthy | 查看 `docker compose logs mysql`；首次初始化失败时可重置 `mysql_data` 卷重新初始化（会清空数据） |
| 图片上传失败/无法读取 | 检查 Nginx 与后端日志；确认 `backend_uploads` 卷存在、后端容器可写 `/app/upload`；确认图片不超过后端 5MB 限制 |
| 修改 `sql/init.sql` 后表结构没有变化 | 该脚本只在首次创建空数据卷时执行；开发环境用 `down -v` 重置，或执行迁移 SQL |
| 修改 `JWT_SECRET` 后旧登录态失效 | 这是预期行为，重新登录即可 |
| 容器中接口验证失败 | 直接访问 `http://localhost:8080/api/...` 由 Nginx 转发；如需查看后端端口，可以在 Compose 中临时为 `backend` 增加 `ports`，但默认不推荐暴露 |

## 11. 生产部署建议

- 必须替换 `.env` 中的 MySQL 密码、JWT 密钥，并确保 `.env` 不进入版本库；
- 不要把 MySQL、后端端口直接暴露到公网；Nginx 是统一入口，生产环境在 Nginx 前再加 HTTPS（如云负载均衡或另一层 HTTPS 反向代理）；
- 定期备份 `mysql_data` 和 `backend_uploads`，并验证恢复流程；
- 根据服务器内存调整 JVM 内存参数；当前镜像以非 root 用户运行后端；
- 如果业务要求强制跑腿员审核，应在应用层调整注册策略，而不是依赖容器网络隔离；
- 接口文档端点默认公开；如不希望公网用户查看文档，可在 Nginx 或网关层限制 `/doc.html`、`/swagger-ui/`、`/v3/api-docs` 的访问；
- 镜像 tag 可按需要固定到具体补丁版本，并定期更新基础镜像。

## 12. 与接口清单的关系

系统接口清单以 [README 第九节](../README.md#九接口清单) 为准（当前共 36 个接口），所有接口均已在代码中添加 OpenAPI 注解，可通过 `/doc.html` 或 `/swagger-ui.html` 查看和调试，并继续使用统一的：

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {}
}
```

`code` 为业务状态码，与 HTTP 状态码保持一致；`message` 为相关信息；`data` 为业务数据。Docker 部署时通过 Nginx 访问的 API 基址为 `http://localhost:${WEB_PORT}/api`。

接口文档相关路径（`/doc.html`、`/swagger-ui.html`、`/swagger-ui/**`、`/webjars/**`、`/v3/api-docs/**`）属于文档与静态资源端点，不计入 36 个业务接口。
