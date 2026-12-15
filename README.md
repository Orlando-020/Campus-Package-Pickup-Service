# 校园跑腿代取平台（campus-runner）

前后端分离的校园跑腿代取平台课程项目。后端使用 Spring Boot + MyBatis + MySQL，前端使用 Vue 3 + Vite + Element Plus。

> 当前处于**工程骨架阶段**：已完成基础工程搭建、统一响应结构、系统接口设计清单和数据库初始化脚本；登录、下单、接单等业务功能将在后续迭代中实现。

## 技术栈

| 分层 | 技术 | 版本 |
| --- | --- | --- |
| 后端基础 | Spring Boot | 3.5.16 |
| 后端语言 | Java | 21 |
| 构建工具 | Maven | 3.9+ |
| 持久层 | MyBatis Spring Boot Starter | 3.0.5 |
| 数据库 | MySQL | 8.0+ |
| JWT | JJWT（api / impl / jackson） | 0.12.7 |
| 密码加密 | spring-security-crypto（仅 BCrypt） | 由 Spring Boot BOM 管理 |
| 辅助库 | Lombok、commons-lang3 | 由 Spring Boot BOM 管理 |
| 前端框架 | Vue | 3.5.47 |
| 前端构建 | Vite | 8.4.3 |
| UI 组件库 | Element Plus | 2.14.9 |
| 状态管理 | Pinia | 4.1.0 |
| 路由 | Vue Router | 5.7.1 |
| HTTP 客户端 | Axios | 1.22.0 |
| 图表 | ECharts | 6.1.0 |

> 版本以 `backend/pom.xml` 和 `frontend/package.json` 为准；后端部分依赖的精确版本由 Spring Boot BOM 统一管理。

## 目录结构

```text
campus-runner/
├── backend/
│   ├── pom.xml
│   └── src/
│       ├── main/
│       │   ├── java/com/campus/runner/
│       │   │   ├── CampusRunnerApplication.java
│       │   │   ├── common/
│       │   │   │   ├── Result.java
│       │   │   │   ├── ResultCode.java
│       │   │   │   └── package-info.java
│       │   │   ├── config/
│       │   │   │   └── package-info.java
│       │   │   ├── controller/
│       │   │   │   └── package-info.java
│       │   │   ├── dto/
│       │   │   │   └── package-info.java
│       │   │   ├── entity/
│       │   │   │   └── package-info.java
│       │   │   ├── mapper/
│       │   │   │   └── package-info.java
│       │   │   ├── service/
│       │   │   │   ├── impl/
│       │   │   │   │   └── package-info.java
│       │   │   │   └── package-info.java
│       │   │   └── vo/
│       │   │       └── package-info.java
│       │   └── resources/
│       │       ├── application.yml
│       │       └── mapper/
│       │           └── .gitkeep
│       └── test/
│           └── java/com/campus/runner/common/
│               └── ResultTest.java
├── frontend/
│   ├── .gitignore
│   ├── index.html
│   ├── package.json
│   ├── package-lock.json
│   ├── vite.config.js
│   ├── public/
│   │   └── favicon.svg
│   └── src/
│       ├── api/
│       │   └── request.js
│       ├── assets/
│       │   └── .gitkeep
│       ├── components/
│       │   └── .gitkeep
│       ├── router/
│       │   └── index.js
│       ├── stores/
│       │   └── index.js
│       ├── views/
│       │   └── HomeView.vue
│       ├── App.vue
│       ├── main.js
│       └── style.css
├── sql/
│   └── 01_init.sql
├── .gitignore
└── README.md
```

### 目录说明

| 路径 | 作用 |
| --- | --- |
| `backend/pom.xml` | Maven 工程配置：Spring Boot、Java 21、MyBatis、MySQL、Lombok、JJWT、BCrypt、commons-lang3 |
| `backend/src/main/java/com/campus/runner/CampusRunnerApplication.java` | Spring Boot 启动类，通过 `@MapperScan` 扫描 `com.campus.runner.mapper` |
| `backend/.../common/` | 通用组件：统一响应 `Result<T>`、响应码 `ResultCode`；后续放业务异常、全局异常处理、常量等 |
| `backend/.../config/` | Spring 配置类：跨域、拦截器、JWT 属性等（后续补充） |
| `backend/.../controller/` | 控制层：REST 接口入口（后续补充） |
| `backend/.../service/`、`service/impl/` | 业务层接口与实现（后续补充） |
| `backend/.../mapper/` | MyBatis Mapper 接口（后续补充） |
| `backend/.../entity/` | 与数据库表对应的实体类（后续补充） |
| `backend/.../dto/` | 请求参数对象（后续补充） |
| `backend/.../vo/` | 返回给前端的视图对象（后续补充） |
| `backend/src/main/resources/application.yml` | 端口、数据源、MyBatis 骨架配置 |
| `backend/src/main/resources/mapper/` | MyBatis XML 映射文件目录 |
| `backend/src/test/` | 后端单元测试，目前包含 `ResultTest` |
| `frontend/` | Vue 3 + Vite 前端工程 |
| `frontend/src/main.js` | 前端入口，注册 Pinia、Vue Router、Element Plus（中文语言包） |
| `frontend/src/App.vue` | 根组件，仅承载 `<router-view />` |
| `frontend/src/router/` | 路由配置，当前只有首页占位路由 |
| `frontend/src/stores/` | Pinia 实例，后续按业务拆分 store |
| `frontend/src/api/` | Axios 实例 `request.js`，后续按模块添加接口文件 |
| `frontend/src/views/` | 页面组件，当前 `HomeView.vue` 为骨架占位页 |
| `frontend/src/components/` | 可复用的业务/通用组件（后续补充） |
| `frontend/src/assets/` | 需要经过 Vite 打包的静态资源（后续补充） |
| `frontend/vite.config.js` | `@` 路径别名、开发服务器 5173 端口、`/api` 反向代理 |
| `frontend/public/` | 原样拷贝到构建产物的静态文件（当前为 favicon） |
| `sql/` | 数据库脚本目录；`01_init.sql` 目前只创建 `campus_runner` 数据库 |
| `.gitignore` | 忽略 `backend/target/`、`frontend/node_modules/`、`frontend/dist/`、日志、IDE 目录、环境变量文件和本地缓存 |

每个 Java 业务包下的 `package-info.java` 只用于保留包目录并说明该包的职责，不代表已存在业务代码。

## 环境要求

- JDK 21（已验证：Microsoft OpenJDK 21.0.13.1）
- Maven 3.9+（已验证：3.9.16）
- MySQL 8.0+
- Node.js `^20.19.0 || >=22.12.0`（已验证：Node.js 26.13.1、npm 11.20.0）

## 快速开始

### 1. 初始化数据库

```bash
cd campus-runner
mysql -u root -p < sql/01_init.sql
```

Windows PowerShell 不支持 `<` 输入重定向，可改用：

```powershell
Get-Content .\sql\01_init.sql | mysql -u root -p
```

`01_init.sql` 只创建 `campus_runner` 数据库（`utf8mb4`），业务表结构会在后续步骤补充。也可以在 MySQL 客户端中直接执行该文件的内容。

### 2. 启动后端

`application.yml` 中的数据库账号密码支持环境变量覆盖：

| 环境变量 | 默认值 | 说明 |
| --- | --- | --- |
| `DB_HOST` | `localhost` | MySQL 主机 |
| `DB_PORT` | `3306` | MySQL 端口 |
| `DB_NAME` | `campus_runner` | 数据库名 |
| `DB_USERNAME` | `root` | 数据库用户名 |
| `DB_PASSWORD` | `123456` | 数据库密码，默认值仅为本地占位，请使用实际密码覆盖 |

PowerShell：

```powershell
cd backend
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "你的数据库密码"
mvn spring-boot:run
```

macOS / Linux：

```bash
cd backend
export DB_USERNAME=root
export DB_PASSWORD='你的数据库密码'
mvn spring-boot:run
```

也可以先构建再运行可执行 JAR：

```bash
cd backend
mvn clean package
java -jar target/campus-runner-0.0.1-SNAPSHOT.jar
```

后端启动后监听 `http://localhost:8080`。当前没有业务 Controller，启动日志中出现 `No MyBatis mapper was found` 属于骨架阶段的正常提示。

> 请勿把真实数据库密码、JWT 密钥等敏感信息提交到仓库。部署环境应使用环境变量或外部配置覆盖默认值。

### 3. 启动前端

```bash
cd frontend
npm install
npm run dev
```

前端开发服务器为 `http://localhost:5173`。前端统一以 `/api` 为请求前缀，开发环境下由 Vite 代理到 `http://localhost:8080`，后端 Controller 也统一使用 `/api` 前缀，因此代理不重写路径。

生产构建与本地预览：

```bash
cd frontend
npm run build
npm run preview
```

本仓库前端工程即由 Vite 脚手架创建，下面是对应的从零创建命令（工程已创建并安装依赖，仅在重建时参考）：

```bash
npm create vite@latest frontend -- --template vue
cd frontend && npm install element-plus axios vue-router pinia echarts
```

### 4. 前后端联调约定

1. 前端页面通过 `src/api/request.js` 中的 Axios 实例发请求，`baseURL` 为 `/api`。
2. 开发环境由 `vite.config.js` 将 `/api/**` 转发到 `http://localhost:8080`。
3. 后端接口路径统一以 `/api` 开头，返回统一响应结构（见下一节）。
4. 当前后端尚未实现认证与业务接口；登录、JWT 校验、全局异常处理等会在后续步骤接入。

## 统一响应格式

后端所有接口统一返回 `com.campus.runner.common.Result<T>`，JSON 固定包含 `code`、`message`、`data` 三个字段：

```json
{
  "code": 200,
  "message": "操作成功",
  "data": null
}
```

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `code` | number | 响应状态码，取值参考 `ResultCode` |
| `message` | string | 响应提示信息，成功默认为“操作成功” |
| `data` | any / null | 业务数据；无数据时为 `null`，该字段始终存在，不会被省略 |

### 状态码约定

| code | 含义 | 说明 |
| --- | --- | --- |
| `200` | 操作成功 | 请求正常处理完成 |
| `400` | 请求参数错误 | 参数缺失、格式错误或业务校验失败 |
| `401` | 未登录 | 缺少、无效或已过期的 JWT |
| `403` | 无操作权限 | 已登录但角色或数据归属不满足要求 |
| `404` | 资源不存在 | 订单、用户等资源不存在 |
| `409` | 数据状态冲突 | 例如订单已被接单、状态不允许当前操作 |
| `500` | 服务器内部错误 | 未预期的服务端异常 |

约定：HTTP 状态码与响应体中的 `code` 保持一致；错误场景后续由全局异常处理器统一返回对应状态码和 `Result.error(...)`。`Result` 只负责响应体结构。

### 工厂方法与使用示例

`Result` 提供以下静态方法：

- `Result.success()`：成功且无数据
- `Result.success(data)`：成功并携带数据
- `Result.success(message, data)`：成功、自定义提示信息并携带数据
- `Result.error(ResultCode)`：使用预定义状态码和默认提示信息
- `Result.error(ResultCode, message)`：使用预定义状态码和自定义提示信息
- `Result.error(code, message)`：使用自定义状态码和提示信息，`data` 固定为 `null`

```java
// 用法示意（业务代码将在后续步骤接入）
Result<Long> published = Result.success("发布成功", 1001L);
Result<Void> notFound = Result.error(ResultCode.NOT_FOUND);
Result<Void> conflict = Result.error(ResultCode.CONFLICT, "订单已被其他同学接单");
```

成功响应（以登录为例）：

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "token": "<jwt-token>",
    "tokenType": "Bearer",
    "expiresIn": 86400,
    "user": {
      "id": 1001,
      "username": "20260001",
      "nickname": "小明",
      "role": "USER"
    }
  }
}
```

失败响应：

```json
{
  "code": 409,
  "message": "订单已被其他同学接单",
  "data": null
}
```

### 分页数据结构

列表接口的 `data` 统一采用以下结构：

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "items": [],
    "total": 0,
    "page": 1,
    "size": 10
  }
}
```

`page` 从 1 开始，默认 `page=1`、`size=10`，`size` 最大 100；`items` 为当前页数据数组，`total` 为总记录数。

## 系统接口设计清单

> 本节是系统接口设计约定与清单，是后续业务开发的实现依据。当前阶段尚未实现对应的 Controller / Service / Mapper；实现时如需调整字段或规则，会同步更新本节。

### 通用约定

- **Base URL**：`http://localhost:8080/api`
- **数据格式**：请求体和响应体均为 `application/json; charset=UTF-8`。
- **鉴权方式**：需要登录的接口在请求头携带 `Authorization: Bearer <token>`；`/api/auth/register`、`/api/auth/login` 为公开接口。
- **角色**：`USER` 为普通用户（既可以发布订单，也可以接单），`ADMIN` 为管理员。注册接口只创建 `USER`。
- **时间与金额**：时间格式统一为 `yyyy-MM-dd HH:mm:ss`（Asia/Shanghai）；赏金单位为元，保留两位小数。
- **权限列说明**：“登录”表示任意已登录用户；“发布者 / 接单者”表示还要满足订单归属校验；“管理员”表示需要 `ADMIN` 角色。

### 枚举定义

| 枚举 | 取值 | 说明 |
| --- | --- | --- |
| 用户角色 | `USER`、`ADMIN` | 普通用户、管理员 |
| 用户状态 | `NORMAL`、`DISABLED` | 正常、已禁用 |
| 订单分类 | `EXPRESS`、`PURCHASE`、`DELIVERY`、`OTHER` | 代取快递、代买物品、代送物品、其他 |
| 订单状态 | `PENDING`、`ACCEPTED`、`DELIVERING`、`DELIVERED`、`COMPLETED`、`CANCELLED` | 待接单、已接单（待取件）、配送中（已取件）、已送达（待确认）、已完成、已取消 |

### 订单状态流转与业务规则

状态流转：

- 接单：`PENDING → ACCEPTED`，`POST /api/errands/{id}/accept`
- 取件：`ACCEPTED → DELIVERING`，`POST /api/errands/{id}/pickup`
- 送达：`DELIVERING → DELIVERED`，`POST /api/errands/{id}/deliver`
- 确认完成：`DELIVERED → COMPLETED`，`POST /api/errands/{id}/confirm`
- 发布者取消：`PENDING → CANCELLED`，`DELETE /api/errands/{id}`
- 管理员取消：`PENDING / ACCEPTED / DELIVERING / DELIVERED → CANCELLED`，`POST /api/admin/errands/{id}/cancel`

业务规则：

1. 用户既可以发布订单，也可以接单，但不能接自己发布的订单；订单被接单后，其他用户不能再次接单。
2. 只有当前接单者可以执行“取件”和“送达”，只有发布者可以执行“确认完成”。
3. 发布者只能在 `PENDING` 状态修改或删除订单；删除采用逻辑取消（状态变为 `CANCELLED`），保留历史记录。
4. 订单完成后（`COMPLETED`），发布者和接单者可以互相评价，每方对同一订单只能评价一次。
5. 管理员可以查看全部用户和订单、启用/禁用用户、取消未完成订单；被禁用的用户不能登录或发起新操作，历史订单与评价保留。
6. 状态变更接口在实现时应使用事务与条件更新，防止并发重复接单；状态不满足时返回 `409`。

### 1. 认证与用户

| 方法 | 路径 | 权限 | 说明 | 请求 | 主要返回数据 |
| --- | --- | --- | --- | --- | --- |
| POST | `/api/auth/register` | 公开 | 注册普通用户 | Body：`username`、`password`、`nickname`、`phone` | 用户摘要：`id`、`username`、`nickname`、`role` |
| POST | `/api/auth/login` | 公开 | 登录并签发 JWT | Body：`username`、`password` | `token`、`tokenType`（固定 `Bearer`）、`expiresIn`（秒）、`user` |
| GET | `/api/users/me` | 登录 | 查询当前用户资料 | 无 | 当前用户资料（不返回密码） |
| PUT | `/api/users/me` | 登录 | 修改个人资料 | Body：`nickname`、`phone` | 更新后的用户资料 |
| PUT | `/api/users/me/password` | 登录 | 修改登录密码 | Body：`oldPassword`、`newPassword` | `null` |

说明：JWT 为无状态令牌，退出登录由前端清除本地令牌；当前设计不提供服务端登出接口。密码仅保存 BCrypt 哈希。

### 2. 跑腿订单

| 方法 | 路径 | 权限 | 说明 | 请求 | 主要返回数据 |
| --- | --- | --- | --- | --- | --- |
| GET | `/api/errands` | 登录 | 接单大厅分页列表，仅返回 `PENDING` 订单 | Query：`page`、`size`、`category`、`keyword` | 分页订单摘要 |
| POST | `/api/errands` | 登录 | 发布跑腿需求 | Body：订单字段（见下表） | 新订单 `id` |
| GET | `/api/errands/{id}` | 登录 | 查看订单详情 | Path：`id` | 订单详情 |
| PUT | `/api/errands/{id}` | 登录（发布者，`PENDING`） | 修改订单 | Path：`id`；Body：订单字段（见下表） | 更新后的订单详情 |
| DELETE | `/api/errands/{id}` | 登录（发布者，`PENDING`） | 取消订单，状态置为 `CANCELLED`（保留历史记录） | Path：`id` | `null` |
| POST | `/api/errands/{id}/accept` | 登录（非发布者，`PENDING`） | 接单 | Path：`id` | 更新后的订单摘要 |
| POST | `/api/errands/{id}/pickup` | 登录（接单者，`ACCEPTED`） | 确认取件，进入配送 | Path：`id` | 更新后的订单摘要 |
| POST | `/api/errands/{id}/deliver` | 登录（接单者，`DELIVERING`） | 确认送达，等待发布者确认 | Path：`id` | 更新后的订单摘要 |
| POST | `/api/errands/{id}/confirm` | 登录（发布者，`DELIVERED`） | 确认订单完成 | Path：`id` | 更新后的订单摘要 |
| GET | `/api/errands/mine/published` | 登录 | 我发布的订单分页列表 | Query：`page`、`size`、`status` | 分页订单摘要 |
| GET | `/api/errands/mine/accepted` | 登录 | 我接单的订单分页列表 | Query：`page`、`size`、`status` | 分页订单摘要 |

发布/修改订单的请求体字段：

| 字段 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| `title` | string | 是 | 需求标题 |
| `description` | string | 是 | 需求说明，例如取件码、物品信息、注意事项 |
| `category` | string | 是 | 订单分类，取 `EXPRESS / PURCHASE / DELIVERY / OTHER` |
| `pickupAddress` | string | 是 | 取件地点或购买地点 |
| `deliveryAddress` | string | 是 | 送达地点（宿舍楼、教室等） |
| `reward` | number | 是 | 赏金，必须大于 0，单位元，最多两位小数 |
| `deadline` | string | 是 | 期望完成时间，格式 `yyyy-MM-dd HH:mm:ss`，必须晚于当前时间 |
| `contactPhone` | string | 是 | 联系用的手机号 |

返回数据说明：

- **订单摘要**：`id`、`title`、`category`、`reward`、`status`、`deadline`、`publisherId`、`runnerId`、`createdAt`。
- **订单详情**：订单摘要的全部字段，再加上 `description`、`pickupAddress`、`deliveryAddress`、`contactPhone` 以及发布者/接单者的昵称等展示信息；不返回用户密码等敏感字段。
- **关键词搜索**：`keyword` 可按标题或描述模糊匹配。

### 3. 评价

| 方法 | 路径 | 权限 | 说明 | 请求 | 主要返回数据 |
| --- | --- | --- | --- | --- | --- |
| POST | `/api/errands/{id}/reviews` | 登录（订单参与者，`COMPLETED`） | 评价订单对方，每方每单一次 | Path：`id`；Body：`score`、`content` | 评价记录：`id`、`score`、`content`、`reviewerId`、`revieweeId`、`createdAt` |
| GET | `/api/users/{id}/reviews` | 登录 | 查看某位用户收到的评价 | Path：`id`；Query：`page`、`size` | 分页评价列表 |

说明：被评价人由当前用户在订单中的身份自动确定（发布者评接单者、接单者评发布者），不需要客户端传入 `revieweeId`；`score` 为 1–5 的整数，`content` 选填、最多 500 字。

### 4. 管理员

| 方法 | 路径 | 权限 | 说明 | 请求 | 主要返回数据 |
| --- | --- | --- | --- | --- | --- |
| GET | `/api/admin/users` | 管理员 | 用户分页列表 | Query：`page`、`size`、`keyword`、`status` | 分页用户列表（不返回密码） |
| PATCH | `/api/admin/users/{id}/status` | 管理员 | 启用或禁用用户 | Path：`id`；Body：`status`（`NORMAL` / `DISABLED`） | 更新后的用户状态 |
| GET | `/api/admin/errands` | 管理员 | 全部订单分页列表 | Query：`page`、`size`、`status`、`keyword` | 分页订单摘要 |
| POST | `/api/admin/errands/{id}/cancel` | 管理员 | 取消未完成订单（已完成、已取消订单不可再取消） | Path：`id` | 更新后的订单摘要 |

### 5. 数据统计（ECharts 图表数据）

| 方法 | 路径 | 权限 | 说明 | 请求 | 主要返回数据 |
| --- | --- | --- | --- | --- | --- |
| GET | `/api/statistics/overview` | 管理员 | 平台概览指标 | 无 | `userCount`、`orderCount`、`statusCounts`、`completionRate` |
| GET | `/api/statistics/errands/trend` | 管理员 | 最近 N 天订单趋势，用于折线图 | Query：`days`（默认 7，范围 1–30） | 数组：`{ date, publishedCount, completedCount }` |
| GET | `/api/statistics/categories` | 管理员 | 各分类订单数量，用于饼图 | 无 | 数组：`{ category, count }` |

字段说明：`statusCounts` 为按订单状态计数的对象（键为订单状态枚举值）；`completionRate` 为完成订单数占全部订单数的比例；趋势数据的 `date` 格式为 `yyyy-MM-dd`。

### 接口清单汇总

| 模块 | 接口数量 | 公开接口 | 登录接口 | 管理员接口 |
| --- | --- | --- | --- | --- |
| 认证与用户 | 5 | 2 | 3 | 0 |
| 跑腿订单 | 11 | 0 | 11 | 0 |
| 评价 | 2 | 0 | 2 | 0 |
| 管理员 | 4 | 0 | 0 | 4 |
| 数据统计 | 3 | 0 | 0 | 3 |
| **合计** | **25** | **2** | **16** | **7** |

## 当前骨架范围与后续计划

已包含：

- 后端 Maven 工程、依赖配置、启动类、`application.yml` 骨架和 `Result` / `ResultCode` 统一响应结构；
- `ResultTest` 单元测试（5 个用例，覆盖工厂方法与 JSON 序列化后 `data` 字段存在性）；
- 前端 Vite + Vue 3 工程、Element Plus / Pinia / Vue Router / Axios / ECharts 依赖、Pinia/Router/Element Plus 入口接入、Axios 实例与 `/api` 代理；
- 数据库初始化脚本 `sql/01_init.sql`（仅创建数据库）；
- 本 README 中的系统接口设计清单。

尚未包含（后续迭代）：

- 数据库业务表（用户、跑腿订单、评价等）与实体类；
- 登录注册、JWT 生成与校验、BCrypt 密码加密、权限拦截；
- 业务 Controller / Service / Mapper 代码；
- 全局异常处理、参数校验、分页封装；
- 前端业务页面、Pinia 业务 store、API 模块、ECharts 图表页面；
- 生产部署配置与更完整的测试。

建议后续按“数据库表设计 → 实体与 Mapper → 通用异常处理与 JWT → 认证与用户 → 订单与状态流转 → 评价、管理员与统计 → 前端页面联调”的顺序推进。
