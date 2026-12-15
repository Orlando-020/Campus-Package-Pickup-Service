# 校园跑腿代取平台（campus-runner）

前后端分离的校园跑腿代取平台课程项目。后端使用 Spring Boot + MyBatis + MySQL，前端使用 Vue 3 + Vite + Element Plus。

> 当前已完成前后端工程骨架、数据库脚本、通用后端基础设施、**用户认证与权限模块**、**跑腿核心业务**（任务类型、订单发布/大厅/抢单/配送/确认/取消、订单轨迹、双向评价与信用分）、**管理员模块**（用户管理、跑腿员审核、全平台订单总览和数据统计）、**前端业务页面**（Vite + Vue 3 + Element Plus：登录注册、任务大厅、发单、订单详情/轨迹/评价、我的订单、管理员侧边菜单、用户管理、跑腿员审核、订单总览和 ECharts 数据看板），以及**后端单元测试与 MockMvc 集成测试**。

## 技术栈

| 分层 | 技术 | 版本 |
| --- | --- | --- |
| 后端基础 | Spring Boot | 3.5.16 |
| 后端语言 | Java | 21 |
| 构建工具 | Maven | 3.9+ |
| 持久层 | MyBatis Spring Boot Starter | 3.0.5 |
| 数据库 | MySQL | 8.0.16+（使用 CHECK 约束） |
| 测试数据库（仅测试） | H2（MySQL 兼容模式） | 由 Spring Boot BOM 管理 |
| JWT | JJWT（api / impl / jackson） | 0.12.7 |
| 密码加密 | spring-security-crypto（仅 BCrypt） | 由 Spring Boot BOM 管理 |
| 辅助库 | Lombok、commons-lang3 | 由 Spring Boot BOM 管理 |
| 前端框架 | Vue | 3.5.47 |
| 前端构建 | Vite | 8.4.3 |
| UI 组件库 | Element Plus | 2.14.9 |
| Element Plus 图标 | @element-plus/icons-vue | 2.3.2 |
| 按需引入插件 | unplugin-auto-import / unplugin-vue-components | 21.1.0 / 32.1.0 |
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
│       │   │   ├── annotation/
│       │   │   │   ├── RequireRole.java
│       │   │   │   └── package-info.java
│       │   │   ├── common/
│       │   │   │   ├── BizException.java
│       │   │   │   ├── GlobalExceptionHandler.java
│       │   │   │   ├── PageResult.java
│       │   │   │   ├── Result.java
│       │   │   │   ├── ResultCode.java
│       │   │   │   └── package-info.java
│       │   │   ├── config/
│       │   │   │   ├── CorsConfig.java
│       │   │   │   ├── JacksonConfig.java
│       │   │   │   ├── PasswordEncoderConfig.java
│       │   │   │   ├── WebMvcConfig.java
│       │   │   │   └── package-info.java
│       │   │   ├── controller/
│       │   │   │   ├── AdminOrderController.java
│       │   │   │   ├── AdminUserController.java
│       │   │   │   ├── OrderController.java
│       │   │   │   ├── ReviewController.java
│       │   │   │   ├── RunnerAuditController.java
│       │   │   │   ├── StatsController.java
│       │   │   │   ├── TaskTypeController.java
│       │   │   │   ├── UserController.java
│       │   │   │   └── package-info.java
│       │   │   ├── dto/
│       │   │   │   ├── CancelOrderRequest.java
│       │   │   │   ├── LoginRequest.java
│       │   │   │   ├── OrderCreateRequest.java
│       │   │   │   ├── ProfileUpdateRequest.java
│       │   │   │   ├── RegisterRequest.java
│       │   │   │   ├── ReviewCreateRequest.java
│       │   │   │   ├── RunnerAuditRequest.java
│       │   │   │   ├── UserRoleRequest.java
│       │   │   │   ├── UserStatusRequest.java
│       │   │   │   └── package-info.java
│       │   │   ├── entity/
│       │   │   │   ├── OrderTask.java
│       │   │   │   ├── OrderTrack.java
│       │   │   │   ├── Review.java
│       │   │   │   ├── SysUser.java
│       │   │   │   ├── TaskType.java
│       │   │   │   └── package-info.java
│       │   │   ├── enums/
│       │   │   │   ├── OrderStatus.java
│       │   │   │   └── package-info.java
│       │   │   ├── interceptor/
│       │   │   │   ├── JwtInterceptor.java
│       │   │   │   └── package-info.java
│       │   │   ├── mapper/
│       │   │   │   ├── OrderTaskMapper.java
│       │   │   │   ├── OrderTrackMapper.java
│       │   │   │   ├── ReviewMapper.java
│       │   │   │   ├── StatsMapper.java
│       │   │   │   ├── SysUserMapper.java
│       │   │   │   ├── TaskTypeMapper.java
│       │   │   │   └── package-info.java
│       │   │   ├── service/
│       │   │   │   ├── impl/
│       │   │   │   │   ├── AdminOrderServiceImpl.java
│       │   │   │   │   ├── AdminUserServiceImpl.java
│       │   │   │   │   ├── OrderServiceImpl.java
│       │   │   │   │   ├── OrderTrackServiceImpl.java
│       │   │   │   │   ├── ReviewServiceImpl.java
│       │   │   │   │   ├── RunnerAuditServiceImpl.java
│       │   │   │   │   ├── StatsServiceImpl.java
│       │   │   │   │   ├── TaskTypeServiceImpl.java
│       │   │   │   │   ├── UserServiceImpl.java
│       │   │   │   │   └── package-info.java
│       │   │   │   ├── AdminOrderService.java
│       │   │   │   ├── AdminUserService.java
│       │   │   │   ├── OrderService.java
│       │   │   │   ├── OrderTrackService.java
│       │   │   │   ├── ReviewService.java
│       │   │   │   ├── RunnerAuditService.java
│       │   │   │   ├── StatsService.java
│       │   │   │   ├── TaskTypeService.java
│       │   │   │   ├── UserService.java
│       │   │   │   └── package-info.java
│       │   │   ├── util/
│       │   │   │   ├── JwtUtil.java
│       │   │   │   └── package-info.java
│       │   │   └── vo/
│       │   │       ├── DailyOrderVO.java
│       │   │       ├── LoginVO.java
│       │   │       ├── OrderDetailVO.java
│       │   │       ├── OrderListVO.java
│       │   │       ├── OrderTrackVO.java
│       │   │       ├── ReviewVO.java
│       │   │       ├── RunnerRankVO.java
│       │   │       ├── StatsOverviewVO.java
│       │   │       ├── TaskTypeDistVO.java
│       │   │       ├── UserVO.java
│       │   │       └── package-info.java
│       │   └── resources/
│       │       ├── application.yml
│       │       └── mapper/
│       │           ├── OrderTaskMapper.xml
│       │           ├── OrderTrackMapper.xml
│       │           ├── ReviewMapper.xml
│       │           ├── StatsMapper.xml
│       │           ├── SysUserMapper.xml
│       │           └── TaskTypeMapper.xml
│       └── test/
│           ├── java/com/campus/runner/
│           │   ├── common/
│           │   │   ├── BizExceptionTest.java
│           │   │   ├── GlobalExceptionHandlerTest.java
│           │   │   ├── PageResultTest.java
│           │   │   └── ResultTest.java
│           │   ├── enums/
│           │   │   └── OrderStatusTest.java
│           │   ├── integration/
│           │   │   ├── AuthIntegrationTest.java
│           │   │   ├── BaseIntegrationTest.java
│           │   │   ├── OrderIntegrationTest.java
│           │   │   └── ReviewIntegrationTest.java
│           │   ├── interceptor/
│           │   │   └── JwtInterceptorTest.java
│           │   ├── mapper/
│           │   │   └── MapperXmlTest.java
│           │   └── util/
│           │       └── JwtUtilTest.java
│           └── resources/
│               ├── application-test.yml
│               └── schema-test.sql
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
│       │   ├── admin.js
│       │   ├── order.js
│       │   ├── review.js
│       │   ├── taskType.js
│       │   └── user.js
│       ├── assets/
│       │   └── .gitkeep
│       ├── components/
│       │   └── ReviewDialog.vue
│       ├── layouts/
│       │   ├── AdminLayout.vue
│       │   └── Layout.vue
│       ├── router/
│       │   └── index.js
│       ├── stores/
│       │   └── user.js
│       ├── utils/
│       │   ├── dict.js
│       │   └── request.js
│       ├── views/
│       │   ├── admin/
│       │   │   ├── Dashboard.vue
│       │   │   ├── OrderOverview.vue
│       │   │   ├── RunnerAudit.vue
│       │   │   └── UserManage.vue
│       │   ├── Hall.vue
│       │   ├── Login.vue
│       │   ├── MyOrders.vue
│       │   ├── OrderDetail.vue
│       │   ├── Publish.vue
│       │   └── Register.vue
│       ├── App.vue
│       ├── main.js
│       └── style.css
├── docs/
│   └── TESTING.md
├── sql/
│   └── init.sql
├── .gitignore
└── README.md
```

### 目录说明

| 路径 | 作用 |
| --- | --- |
| `backend/pom.xml` | Maven 工程配置：Spring Boot、Java 21、MyBatis、MySQL、Lombok、JJWT、BCrypt、commons-lang3；测试作用域引入 H2 |
| `backend/src/main/java/com/campus/runner/CampusRunnerApplication.java` | Spring Boot 启动类，通过 `@MapperScan` 扫描 `com.campus.runner.mapper` |
| `backend/.../annotation/` | 自定义注解：`@RequireRole` 角色权限注解 |
| `backend/.../common/` | 通用组件：`Result<T>` 统一响应、`ResultCode` 响应码、`PageResult<T>` 分页结果、`BizException` 业务异常、`GlobalExceptionHandler` 全局异常处理 |
| `backend/.../config/` | Spring 配置：跨域 `CorsConfig`、JWT 拦截器注册 `WebMvcConfig`、BCrypt 密码编码器 `PasswordEncoderConfig`、Jackson 时间格式 `JacksonConfig` |
| `backend/.../controller/` | 控制层：`UserController`（认证）、`TaskTypeController`（任务类型）、`OrderController`（订单）、`ReviewController`（评价），以及管理员 `AdminUserController`、`RunnerAuditController`、`AdminOrderController` 和 `StatsController` |
| `backend/.../service/`、`service/impl/` | 业务层接口与实现：`UserService`、`TaskTypeService`、`OrderService`、`OrderTrackService`、`ReviewService`，以及 `AdminUserService`、`RunnerAuditService`、`AdminOrderService`、`StatsService` 及各自实现类 |
| `backend/.../mapper/` | 6 个 MyBatis Mapper 接口（`@Mapper`）：5 个实体表 Mapper，以及集中存放聚合查询的 `StatsMapper` |
| `backend/.../entity/` | 5 张表对应的实体类（`SysUser`、`TaskType`、`OrderTask`、`OrderTrack`、`Review`，Lombok `@Data`） |
| `backend/.../enums/` | 订单状态枚举 `OrderStatus` 及 `canTransfer(from, to)` 合法流转判断 |
| `backend/.../interceptor/` | `JwtInterceptor`：JWT 登录校验、request attribute 注入与 `@RequireRole` 角色校验 |
| `backend/.../util/` | `JwtUtil`：JWT 签发、解析、userId / role 提取 |
| `backend/.../dto/` | 请求参数对象：注册/登录/资料修改、发布订单、取消订单、提交评价，以及管理员调整用户状态/角色和审核跑腿员认证 |
| `backend/.../vo/` | 返回给前端的视图对象：`UserVO`、`LoginVO`、订单/轨迹/评价 VO，以及统计 VO（`StatsOverviewVO`、`TaskTypeDistVO`、`DailyOrderVO`、`RunnerRankVO`）；不包含密码 |
| `backend/src/main/resources/application.yml` | 端口、数据源（默认 `campus_runner`，root/123456）、MyBatis、JWT（secret 与 expire=86400000）配置 |
| `backend/src/main/resources/mapper/` | 6 个 Mapper XML：基础 CRUD、订单抢单乐观锁、管理员用户/订单筛选，以及 `StatsMapper.xml` 中的 COUNT / GROUP BY / DATE(create_time) 聚合 SQL |
| `backend/src/test/` | 后端测试：28 个单元测试，以及 11 个 `@SpringBootTest + @AutoConfigureMockMvc` 集成测试；`integration/` 下含认证/权限、订单/并发、评价测试，`resources/` 下含 H2 测试 profile 与测试 schema |
| `frontend/` | Vue 3 + Vite 前端工程（Element Plus 按需引入、图标全局注册、ECharts 数据看板） |
| `frontend/src/main.js` | 应用入口：全局注册图标，安装 Pinia 与 Vue Router；引入 ElMessage/ElMessageBox 样式，Element Plus 组件由 Vite 插件按需加载 |
| `frontend/src/App.vue` | 根组件：使用 `el-config-provider` 设置中文 locale，内部渲染 `<router-view />` |
| `frontend/src/router/` | 路由表与全局前置守卫：登录/注册公开；未登录跳转 `/login`；用户端使用 `Layout`，管理端 `/admin/*` 使用 `AdminLayout` 且仅 `ADMIN` 可访问 |
| `frontend/src/stores/` | Pinia 用户状态 `user.js`：`token` / `userInfo` / `role`，支持登录、退出、刷新用户信息和 localStorage 持久化 |
| `frontend/src/utils/` | `request.js`：Axios 实例，注入 JWT 请求头并统一处理 `code`、401、403 和错误提示；`dict.js`：角色、认证状态、订单状态字典及标签配色 |
| `frontend/src/api/` | 接口模块：`user.js`、`taskType.js`、`order.js`、`review.js`、`admin.js`，分别对接用户、任务类型、订单、评价和管理端统计接口 |
| `frontend/src/layouts/` | 用户端顶部导航布局 `Layout.vue`（含管理后台入口、用户下拉与个人信息弹窗）；管理端侧边菜单布局 `AdminLayout.vue` |
| `frontend/src/views/` | 已实现登录/注册、任务大厅、发单、订单详情、我的订单；`admin/` 下实现数据看板、用户管理、跑腿员审核和订单总览 |
| `frontend/src/components/` | 可复用组件：订单评价弹窗 `ReviewDialog.vue`（`el-rate` 星级 + 文字评价，提交后通知父页面刷新） |
| `frontend/src/assets/` | 需要经过 Vite 打包的静态资源目录 |
| `frontend/vite.config.js` | Vue 插件、Element Plus 自动按需引入、`@` 路径别名、5173 端口与 `/api` → `http://localhost:8080`（`changeOrigin: true`）代理 |
| `frontend/public/` | 原样拷贝到构建产物的静态文件（当前为 favicon） |
| `sql/init.sql` | 数据库初始化脚本：创建 `campus_runner`、5 张业务表、索引、外键、CHECK 约束和预置数据 |
| `docs/TESTING.md` | 测试说明：MockMvc 集成测试、39 条功能/手工测试用例实际结果、潜在 bug 清单与修复建议 |
| `.gitignore` | 忽略 `backend/target/`、`frontend/node_modules/`、`frontend/dist/`、日志、IDE 目录、环境变量文件和本地缓存 |

`package-info.java` 用于说明各包职责；前后端业务页面已接通，个人信息编辑等增强功能仍可继续迭代。

## 环境要求

- JDK 21
- Maven 3.9+
- MySQL 8.0.16+（脚本使用 CHECK 约束，8.0.16 起才会真正生效；脚本已在 MySQL 8.0.46 上验证）
- Node.js `^20.19.0 || >=22.12.0`（已验证：Node.js 26.13.1、npm 11.20.0）

## 快速开始

### 1. 初始化数据库

```bash
cd campus-runner
mysql -u root -p < sql/init.sql
```

Windows PowerShell 不支持 `<` 输入重定向，可改用：

```powershell
cmd /c "mysql -u root -p --default-character-set=utf8mb4 < sql\init.sql"
```

> **注意**：`sql/init.sql` 会先按外键依赖逆序删除 5 张旧表，再重新建表并写入预置数据，重复执行会清空这 5 张表之前的数据。它适合课程演示和初始化环境，不要在有重要数据的库上直接执行。
>
> 脚本执行完成后会：创建 `campus_runner` 数据库和 5 张表，写入 3 个演示账号和 6 条任务类型数据。

演示账号（明文密码仅用于课程演示，SQL 中 `password` 存的是 BCrypt 密文）：

| 用户名 | 明文密码 | 角色 | cert_status | 说明 |
| --- | --- | --- | --- | --- |
| `admin` | `admin123` | `ADMIN` | 0 | 平台管理员 |
| `student` | `student123` | `USER` | 0 | 普通用户 |
| `runner01` | `runner123` | `RUNNER` | 2 | 已通过认证的跑腿员 |

> 这三个账号仅用于本地演示。部署到真实环境前必须修改密码，并且不要把真实密码写进仓库。

### 2. 启动后端

`application.yml` 中已写入课程要求的本地默认配置：

| 配置项 | 值 | 说明 |
| --- | --- | --- |
| `spring.datasource.url` | `jdbc:mysql://localhost:3306/campus_runner?...` | 本地 MySQL 8 的 `campus_runner` 库 |
| `spring.datasource.username` | `root` | 数据库用户名 |
| `spring.datasource.password` | `123456` | 数据库密码（仅本地课程环境占位） |
| `mybatis.mapper-locations` | `classpath:mapper/*.xml` | Mapper XML 位置 |
| `mybatis.type-aliases-package` | `com.campus.runner.entity` | 实体类别名包 |
| `mybatis.configuration.map-underscore-to-camel-case` | `true` | 下划线列名转驼峰属性 |
| `jwt.secret` | 本地开发占位密钥（不少于 32 字节） | JWT 签名密钥，生产环境必须替换 |
| `jwt.expire` | `86400000` | JWT 有效期（毫秒，24 小时） |

如果本机 MySQL 的账号或密码与默认值不同，可以修改 `application.yml`，或使用 Spring Boot 的标准环境变量覆盖（如 `SPRING_DATASOURCE_USERNAME`、`SPRING_DATASOURCE_PASSWORD`；JWT 密钥可用 `JWT_SECRET` 覆盖）。例如：

```powershell
cd backend
$env:SPRING_DATASOURCE_PASSWORD = "你的数据库密码"
mvn spring-boot:run
```

```bash
cd backend
export SPRING_DATASOURCE_PASSWORD='你的数据库密码'
mvn spring-boot:run
```

也可以先构建再运行可执行 JAR：

```bash
cd backend
mvn clean package
java -jar target/campus-runner-0.0.1-SNAPSHOT.jar
```

后端启动后监听 `http://localhost:8080`。当前已注册 6 个 Mapper，Controller 覆盖认证、任务类型、订单、评价、管理员用户管理、跑腿员审核、管理员订单总览和数据统计；启动时 MyBatis 会解析 `resources/mapper` 下的 XML。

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
cd frontend
npm install element-plus @element-plus/icons-vue axios vue-router pinia echarts
npm install -D unplugin-auto-import unplugin-vue-components
```

### 4. 前后端联调约定

1. 前端统一通过 `frontend/src/utils/request.js` 中的 Axios 实例发请求，`baseURL` 为空，调用时使用完整的 `/api/...` 路径；请求拦截器从 localStorage 读取 `token` 并注入 `Authorization: Bearer <token>`。
2. 开发环境由 `vite.config.js` 将 `/api/**` 转发到 `http://localhost:8080`。
3. 后端接口路径统一以 `/api` 开头，返回统一响应结构（见“统一响应格式”）；前端响应拦截器校验 `code !== 200` 并统一提示，业务代码保留完整 `{ code, message, data }` 结构并通过 `res.data` 取业务数据。
4. 当前后端已实现认证与用户（`/api/user/**`）、任务类型（`/api/task-type/**`）、订单（`/api/order/**`）、评价（`/api/review/**`）、管理员用户/审核/订单总览（`/api/admin/user/**`、`/api/admin/runner/**`、`/api/admin/order/**`）和数据统计（`/api/admin/stats/**`）。调用受保护接口时需携带 `Authorization: Bearer <token>`：无 token、非法或过期 token 返回 401，角色不满足 `@RequireRole` 返回 403，管理员接口要求 `ADMIN` 角色。前端已完成登录、注册、用户状态、主布局，以及任务大厅、发单、订单详情、我的订单和管理端全部业务页面与接口对接。

## 数据库设计

数据库脚本见 [`sql/init.sql`](sql/init.sql)。数据库为 `campus_runner`，字符集 `utf8mb4`，排序规则 `utf8mb4_0900_ai_ci`，全部使用 InnoDB 引擎；每张表和每个字段都有 COMMENT。

### 表关系

```text
sys_user  1 ──── N  order_task      （publisher_id，发布者）
sys_user  1 ──── N  order_task      （runner_id，接单跑腿员，可空）
task_type 1 ──── N  order_task      （task_type_id）
order_task 1 ─── N  order_track     （order_id，状态轨迹）
order_task 1 ─── N  review          （order_id，每单最多两条评价）
sys_user  1 ──── N  order_track     （operator_id，操作人，可空）
sys_user  1 ─── N  review           （reviewer_id / reviewee_id）
```

| 表名 | 中文名 | 作用 |
| --- | --- | --- |
| `sys_user` | 用户表 | 统一存储普通用户、跑腿员、管理员；包含角色、跑腿员认证状态、信用分、账号状态 |
| `task_type` | 任务类型表 | 维护取快递、代买、代送文件、打印、排队、其他 6 类任务，供发布订单时选择 |
| `order_task` | 订单主表 | 存储订单编号、任务类型、发布者、接单跑腿员、赏金、地址、状态、乐观锁版本等 |
| `order_track` | 订单轨迹表 | 记录订单每次状态变更及操作人，用于订单进度时间线 |
| `review` | 评价表 | 记录订单完成后发布者与跑腿员之间的双向评价 |

### 建表设计说明（答辩讲解）

以下按表说明每个设计点的原因。SQL 中每一列也都有对应的 `COMMENT`，可以直接对照 `sql/init.sql` 讲解。

#### 1. `sys_user` 用户表

- **三种角色共用一张表**：普通用户、跑腿员、管理员都需要登录、昵称、手机号、头像、状态等公共字段，放在同一张 `sys_user` 表可以避免重复的账号逻辑；用 `role` 区分角色，登录后由同一个认证流程处理。
- **`id BIGINT NOT NULL AUTO_INCREMENT`**：代理主键，自增、无业务含义；其他表的用户外键统一使用 `BIGINT`，与主键类型保持一致。
- **`username VARCHAR(50)` + 唯一索引**：登录账号唯一，使用 `uk_sys_user_username` 唯一索引在数据库层兜底防止重复注册。
- **`password VARCHAR(100)`**：只保存 BCrypt 密文。BCrypt 结果固定 60 个字符，因此预留到 100 个字符；明文密码不落库。预置账号的密文由 Spring Security 的 `BCryptPasswordEncoder` 同款算法生成（cost=10，`$2a$` 前缀）。
- **`nickname`、`phone`、`avatar`**：基础资料。昵称非空并给默认空字符串，手机号、头像允许为空，方便注册时逐步完善资料。
- **`role VARCHAR(20)`**：取值 `USER / RUNNER / ADMIN`，默认 `USER`。这里用 `VARCHAR` 而不是 `ENUM`，一是需求要求 `VARCHAR(20)`，二是后续如果要增加角色，修改 CHECK 约束比修改 ENUM 定义更灵活。`CHECK` 约束在数据库层限制非法角色。
- **`cert_status TINYINT`**：单独记录跑腿员认证进度：`0` 未认证、`1` 待审核、`2` 已通过、`3` 已驳回。把“角色”和“认证状态”拆开的原因是：普通用户提交认证申请时角色仍然是 `USER`，审核通过后才把 `role` 升级为 `RUNNER`；申请被驳回时保留 `cert_status=3`，用户仍然可以重新申请。这比只有角色字段更能表达认证流程。
- **`credit_score INT`**：信用分，默认 `100`，`CHECK (credit_score >= 0)` 防止出现负分。后续可由订单完成、取消、评价等业务调整。
- **`status TINYINT`**：账号状态，`1` 正常、`0` 禁用。用户不做物理删除，而是禁用，保证历史订单和评价仍能关联到用户，避免外键悬空或历史数据丢失。
- **`create_time` / `update_time`**：`DATETIME` 类型，默认 `CURRENT_TIMESTAMP`；`update_time` 额外设置 `ON UPDATE CURRENT_TIMESTAMP`，记录更新时自动刷新，业务代码无需手动维护。
- **索引**：`uk_sys_user_username` 保证账号唯一；`idx_sys_user_role_status (role, status)` 服务管理端按角色、状态筛选；`idx_sys_user_cert_status` 服务管理员查询待审核跑腿员列表。
- **CHECK 约束**：角色、认证状态、信用分、账号状态的取值都在数据库层校验，防止绕过应用直接写库造成脏数据。

#### 2. `task_type` 任务类型表

- **独立字典表**：任务类型是固定的业务字典（取快递、代买、代送文件、打印、排队、其他）。独立成表后，`order_task.task_type_id` 可以通过外键引用，避免订单表里直接存中文字符串造成冗余和不一致。
- **`name VARCHAR(30)` + 唯一索引**：任务类型名称不能重复；`uk_task_type_name` 保证六个类型唯一。
- **`icon VARCHAR(255)`**：保存前端图标标识（如 `express`、`shopping`）或图片 URL，具体图标由前端映射；默认空字符串避免 NULL 参与前端判断。
- **`sort_order INT`**：排序值，数值越小越靠前，前端按此字段升序展示；建普通索引 `idx_task_type_sort_order` 支持排序查询。
- **为什么没有 `update_time`**：任务类型属于初始化字典数据，课程项目中只读，需求只要求 `create_time`，保持字段精简。
- **外键删除策略**：`order_task.task_type_id` 对 `task_type.id` 使用 `RESTRICT`，已经被订单引用的任务类型不允许物理删除，避免历史订单失去类型信息。

#### 3. `order_task` 订单主表

- **`id` 与 `order_no` 分离**：`id` 是自增主键，供外键关联；`order_no VARCHAR(64)` 是展示给用户的业务订单号，加唯一索引 `uk_order_task_order_no`。两个“编号”分离，后续改订单号生成规则不会影响主键和外键。
- **`task_type_id`、`publisher_id`、`runner_id` 外键**：分别关联任务类型、发布者、接单跑腿员。发布者必填；`runner_id` 可空，未接单时为 `NULL`，接单成功后写入跑腿员 ID。外键统一 `ON DELETE RESTRICT`，因为用户只做禁用、订单只做取消，不做物理删除；这样能保留完整历史。
- **`reward DECIMAL(10,2)`**：赏金用定点数，不用 `FLOAT/DOUBLE`，避免金额计算精度丢失；`DECIMAL(10,2)` 表示总共最多 10 位、其中 2 位小数，单位元。`CHECK (reward >= 0)` 在数据库层防止负数赏金，具体“必须大于 0”的规则由业务层校验。
- **`pickup_addr`、`delivery_addr`、`contact` 必填**：取件/购买地点、送达地点、联系方式是订单履约必需信息，设置为 `NOT NULL`；`remark` 允许为空，存放取件码、物品信息、特殊要求等补充说明。
- **`expect_time DATETIME`**：期望完成时间，用 `DATETIME` 便于比较和按时间查询。
- **`status VARCHAR(20)`**：订单生命周期状态，默认 `PENDING`：
  - `PENDING` 待接单；
  - `ACCEPTED` 已接单，等待取件；
  - `DELIVERING` 配送中，跑腿员已取件；
  - `DONE` 已完成，等待双方评价；
  - `REVIEWED` 双方均已评价；
  - `CANCELLED` 已取消。
  用 `VARCHAR(20)` + CHECK 约束而不是 ENUM，与角色字段同理：可读性好、后续扩展状态时只需调整 CHECK。状态机由业务层通过 `OrderStatus.canTransfer` 控制：`PENDING → ACCEPTED → DELIVERING → DONE → REVIEWED`；取消分支为 `PENDING → CANCELLED`（发布方取消无需说明，管理员也可取消）和 `ACCEPTED → CANCELLED`（发布方取消必须填写说明，管理员也可取消），`DELIVERING` 及之后的状态不能取消。
- **`version INT DEFAULT 0`（抢单乐观锁）**：多个跑腿员同时抢同一单时，如果直接“先查再改”容易发生并发重复接单。接单 SQL 使用条件更新：
  ```sql
  UPDATE order_task
  SET runner_id = ?, status = 'ACCEPTED', version = version + 1
  WHERE id = ? AND status = 'PENDING' AND version = ?
  ```
  只有一个事务能更新成功（影响行数为 1），其他事务影响行数为 0，业务层返回 `409` 冲突。这样不需要 `SELECT ... FOR UPDATE` 悲观锁，并发性能更好，也正好利用了 `version` 字段。
- **`create_time` / `update_time`**：创建时间、更新时间自动维护；`CHECK (version >= 0)` 防止版本号为负。
- **索引设计**：
  - `uk_order_task_order_no (order_no)`：订单号唯一；
  - `idx_order_task_status (status)`：按状态筛选（接单大厅、管理端列表、统计）；
  - `idx_order_task_create_time (create_time)`：按创建时间排序/范围查询；
  - `idx_order_task_task_type_id`、`idx_order_task_publisher_id`、`idx_order_task_runner_id`：外键列索引。InnoDB 要求外键列有索引，同时也能加速“某发布者的订单”“某跑腿员接的单”“按任务类型筛选”等查询。
  - 后续如果接单大厅的 `WHERE status = 'PENDING' ORDER BY create_time DESC` 查询量很大，可以进一步把两个索引合并为组合索引 `(status, create_time)` 做覆盖优化；当前按需求分别建立两个普通索引，结构更直观。
- **CHECK 约束**：`status` 只能取 6 个状态值、`reward >= 0`、`version >= 0`、`runner_id` 为空或不能等于 `publisher_id`（数据库层兜底禁止接自己的单）。

#### 4. `order_track` 订单轨迹表

- **为什么要轨迹表**：订单状态每次变化都需要留下记录，让发布者、跑腿员和管理员能看到完整时间线，出现纠纷时也可追溯；它和订单主表是“一对多”关系。
- **`order_id`**：外键关联 `order_task.id`，`ON DELETE CASCADE`：轨迹离开订单没有独立意义，若订单被物理删除，轨迹随之清理；正常业务流程只取消订单、不物理删除，所以历史轨迹仍会保留。
- **`from_status`、`to_status VARCHAR(20)`**：分别记录变更前、变更后状态。发布订单时没有“变更前状态”，所以 `from_status` 允许为 `NULL`；后续接单、取件、完成、取消、双方评价完成等都会写入前后状态。字段与 `order_task.status` 保持相同类型和 CHECK 约束，保证轨迹状态值合法。
- **`operator_id`**：本次操作人，关联 `sys_user.id`。普通操作记录当前登录用户；系统自动触发的状态变化（例如双方评价完成，系统把订单从 `DONE` 改为 `REVIEWED`）可以为 `NULL`。外键 `ON DELETE SET NULL`，即使未来删除操作人，轨迹记录仍保留。
- **`description VARCHAR(255)`**：给人看的轨迹描述，例如“创建”“抢单成功”“开始配送”“确认完成”“双方评价完成”“取消订单”，前端可直接按时间线展示。
- **`create_time`**：轨迹产生时间，默认当前时间；按时间升序即为订单进度。
- **索引**：`idx_order_track_order_time (order_id, create_time)` 直接服务“查询某订单轨迹并按时间排序”，同时覆盖 `order_id` 外键；`idx_order_track_operator_id` 覆盖操作人外键。
- **事务一致性**：实现业务代码时，“修改订单状态 + 插入轨迹”必须在同一个 `@Transactional` 事务内，避免状态变了却没有轨迹或反之。

#### 5. `review` 评价表

- **单向记录、双向评价**：一行表示“某评价人对某订单的对方的一条评价”。发布者评跑腿员、跑腿员评发布者各存一行，通过 `role_type` 区分方向：
  - `USER_TO_RUNNER`：发布者评跑腿员；
  - `RUNNER_TO_USER`：跑腿员评发布者。
  这样不需要拆成两张评价表，查询“某用户收到的评价”也只需要按 `reviewee_id` 查询。
- **`order_id`、`reviewer_id`、`reviewee_id`**：三个外键分别关联订单、评价人、被评价人。`reviewer_id`、`reviewee_id` 使用 `ON DELETE RESTRICT`，用户不物理删除；`order_id` 使用 `ON DELETE CASCADE`。
- **唯一索引 `uk_review_order_reviewer (order_id, reviewer_id)`**：同一评价人对同一订单只能评价一次。结合业务层“只有订单参与者才能评价”，一个订单最多两条评价（发布者一条、跑腿员一条），即使前端重复提交也不会产生重复评价。
- **`score TINYINT`**：1–5 星评分，`CHECK (score BETWEEN 1 AND 5)` 在数据库层限制范围；用 `TINYINT` 节省空间。
- **`content VARCHAR(500)`**：评价内容，选填，最多 500 字。
- **`role_type VARCHAR(20)`**：评价方向，CHECK 约束限制为两个枚举值；具体方向由业务层根据当前用户在订单中的身份推导，客户端不需要传。
- **`chk_review_not_self`**：`reviewer_id <> reviewee_id`，防止自己评价自己。
- **索引**：`idx_review_reviewee_id` 支持“查看某用户收到的评价”；`idx_review_reviewer_id` 支持评价人外键和“我发出的评价”；`(order_id, reviewer_id)` 唯一索引的最左列 `order_id` 也覆盖了订单外键查询。
- **`create_time`**：评价时间，默认当前时间。

### 预置数据

- **用户**：`admin` / `admin123`（ADMIN，未认证）、`student` / `student123`（USER，未认证）、`runner01` / `runner123`（RUNNER，`cert_status=2` 已通过认证）。`password` 列均为 Spring Security BCrypt（cost=10，`$2a$` 前缀，长度 60）密文；SQL 注释里写明了对应的明文密码。
- **任务类型**：

| id | name | icon | sort_order |
| --- | --- | --- | --- |
| 1 | 取快递 | express | 1 |
| 2 | 代买 | shopping | 2 |
| 3 | 代送文件 | document | 3 |
| 4 | 打印 | print | 4 |
| 5 | 排队 | queue | 5 |
| 6 | 其他 | other | 6 |

### 脚本特点与扩展建议

- **可重复执行**：脚本开头按 `review → order_track → order_task → task_type → sys_user` 的外键逆序删表，再按 `sys_user → task_type → order_task → order_track → review` 的顺序建表，避免外键依赖报错。也正因为会重建表，脚本只用于初始化/演示。
- **数据完整性**：主键、唯一键、外键、CHECK 约束四层约束；金额用 DECIMAL；时间字段自动维护。
- **用户与订单不做物理删除**：用户用 `status=0` 禁用，订单用 `CANCELLED` 表达取消，保证订单轨迹、评价等历史数据完整。
- **后续可扩展**：可增加“信用分变更流水”表、订单举报/申诉表、文件上传表等；订单列表查询量增大后可补充组合索引 `(status, create_time)`；当前脚本没有使用存储过程或触发器，状态机与轨迹写入放在业务事务中，便于调试和答辩演示。
- **答辩时可选的重点**：为什么角色和状态用 `VARCHAR + CHECK` 而不是 ENUM；为什么认证状态要单独存；为什么用 `DECIMAL` 而不是浮点数；`version` 乐观锁如何防止重复接单；轨迹表为什么要记录前后状态和操作人；评价表唯一索引为什么是 `(order_id, reviewer_id)`。

## 后端基础设施

后端已具备以下基础设施与业务组件：

| 组件 | 位置 | 说明 |
| --- | --- | --- |
| 配置文件 | `backend/src/main/resources/application.yml` | 端口 8080；数据源默认连接 `campus_runner`（root/123456，可用环境变量覆盖）；MyBatis 配置 `mapper-locations=classpath:mapper/*.xml`、`type-aliases-package=com.campus.runner.entity`、`map-underscore-to-camel-case=true`；`jwt.secret` 与 `jwt.expire=86400000` |
| 统一响应 | `common/Result.java` | `code`、`message`、`data`，提供 `ok()` / `fail()` 系列静态方法 |
| 分页结果 | `common/PageResult.java` | `total`、`list`、`pageNum`、`pageSize` |
| 业务异常 | `common/BizException.java` | 运行时异常，携带 `code` 和 `message`；`new BizException("...")` 默认使用 400 |
| 全局异常处理 | `common/GlobalExceptionHandler.java` | `@RestControllerAdvice`，捕获 `BizException`、请求体解析异常、请求方法不支持异常与 `Exception`，统一返回 `Result.fail(...)` 并设置对应 HTTP 状态码 |
| 跨域配置 | `config/CorsConfig.java` | 放行 `http://localhost:5173`，允许 GET/POST/PUT/PATCH/DELETE/OPTIONS 与任意请求头 |
| 密码编码器 | `config/PasswordEncoderConfig.java` | 注册 `BCryptPasswordEncoder` Bean，用于注册加密与登录密码比对 |
| JWT 工具 | `util/JwtUtil.java` | HS256 签发与校验 JWT；提供 `generateToken(userId, role)`、`parseToken`、`getUserIdFromToken`、`getRoleFromToken` |
| 登录拦截器 | `interceptor/JwtInterceptor.java` | 拦截 `/api/**`；读取 `Authorization: Bearer <token>`，失败返回 401 Result；成功写入 `userId`、`role` request attribute；校验 `@RequireRole`，越权返回 403 Result |
| 拦截器注册 | `config/WebMvcConfig.java` | 注册 `JwtInterceptor`：`addPathPatterns("/api/**")`，放行 `/api/user/login`、`/api/user/register` |
| 权限注解 | `annotation/RequireRole.java` | 可标注在 Controller 类或方法上，声明允许访问的角色列表；方法上的注解优先于类上的注解 |
| 时间格式 | `config/JacksonConfig.java` | `LocalDateTime` 统一输出 `yyyy-MM-dd HH:mm:ss`；反序列化兼容该格式与 ISO-8601 |
| 用户认证模块 | `controller/UserController.java`、`service/UserService.java`、`service/impl/UserServiceImpl.java` | 注册、登录、当前用户信息、跑腿员申请、个人资料修改；DTO/VO 见 `dto/`、`vo/` |
| 任务类型模块 | `controller/TaskTypeController.java`、`service/TaskTypeService.java`、`service/impl/TaskTypeServiceImpl.java` | `GET /api/task-type/list` 按 `sort_order` 返回所有任务类型；当前表无启用状态字段，全部视为启用 |
| 订单模块 | `controller/OrderController.java`、`service/OrderService.java`、`service/impl/OrderServiceImpl.java` | 发布、我发布的、取消、确认完成、接单大厅、抢单、开始配送、我接的单、订单详情（含轨迹与可见性校验） |
| 订单轨迹模块 | `service/OrderTrackService.java`、`service/impl/OrderTrackServiceImpl.java` | 统一封装 `recordTrack(orderId, from, to, desc)`：校验 `OrderStatus.canTransfer`，从当前请求上下文读取操作人并写入 `order_track` |
| 评价模块 | `controller/ReviewController.java`、`service/ReviewService.java`、`service/impl/ReviewServiceImpl.java` | 提交评价与查看订单双向评价；自动判断评价方向、更新信用分，双方均评价后订单变为 `REVIEWED` |
| 管理员用户模块 | `controller/AdminUserController.java`、`service/AdminUserService.java`、`service/impl/AdminUserServiceImpl.java` | 用户分页查询（role / username 关键字）、启用/禁用、调整角色；整类 `@RequireRole({"ADMIN"})` |
| 跑腿员审核模块 | `controller/RunnerAuditController.java`、`service/RunnerAuditService.java`、`service/impl/RunnerAuditServiceImpl.java` | 待审核列表与通过/驳回；通过后 `role=RUNNER`、`cert_status=2`，驳回后 `role=USER`、`cert_status=3` |
| 管理员订单总览 | `controller/AdminOrderController.java`、`service/AdminOrderService.java`、`service/impl/AdminOrderServiceImpl.java` | 全平台订单分页列表，支持 status 与 create_time 范围筛选 |
| 数据统计模块 | `controller/StatsController.java`、`service/StatsService.java`、`service/impl/StatsServiceImpl.java`、`mapper/StatsMapper.java`、`mapper/StatsMapper.xml` | 概览、任务类型分布、每日订单量、跑腿员接单排行；聚合 SQL 集中在 `StatsMapper.xml` |
| 订单状态枚举 | `enums/OrderStatus.java` | 6 个状态与 `canTransfer(from, to)` 合法流转判断 |
| 实体类 | `entity/*.java` | `SysUser`、`TaskType`、`OrderTask`、`OrderTrack`、`Review`，均使用 Lombok `@Data` |
| Mapper 接口 | `mapper/*.java` | 5 个实体表 `@Mapper` 接口 + `StatsMapper`：基础 CRUD、登录查重、信用分原子更新、大厅/我的订单查询、轨迹与评价查询、抢单乐观锁、管理员筛选与聚合统计 |
| Mapper XML | `resources/mapper/*.xml` | 与 6 个接口一一对应；包含动态查询与更新 SQL，以及 COUNT / GROUP BY / DATE(create_time) 聚合 SQL |

### 实体、Mapper 与表对应关系

| 数据表 | 实体类 | Mapper 接口 | XML 文件 |
| --- | --- | --- | --- |
| `sys_user` | `SysUser` | `SysUserMapper` | `SysUserMapper.xml` |
| `task_type` | `TaskType` | `TaskTypeMapper` | `TaskTypeMapper.xml` |
| `order_task` | `OrderTask` | `OrderTaskMapper` | `OrderTaskMapper.xml` |
| `order_track` | `OrderTrack` | `OrderTrackMapper` | `OrderTrackMapper.xml` |
| `review` | `Review` | `ReviewMapper` | `ReviewMapper.xml` |

说明：

- `StatsMapper` / `StatsMapper.xml` 不对应单独的实体表，专门提供管理端统计的聚合查询；管理员用户列表和对订单总览的查询分别扩展在 `SysUserMapper` 和 `OrderTaskMapper` 中。
- `insert` 与 `updateById` 使用动态 SQL，只写入/更新非空字段，`create_time`、`update_time` 等由数据库默认值维护；`insert` 通过 `useGeneratedKeys` 回填自增主键。
- `selectList(@Param("offset") int offset, @Param("limit") int limit)` 使用 `LIMIT #{offset}, #{limit}` 分页，`offset` 从 0 开始；`count()` 为 `PageResult.total` 提供总数。服务层后续按 `offset = (pageNum - 1) * pageSize` 计算偏移量。
- `OrderTask.status` 和 `OrderTrack.fromStatus/toStatus` 使用 `OrderStatus` 枚举，MyBatis 默认按枚举名称与数据库 `VARCHAR` 列互相映射。
- 抢单乐观锁方法：

  ```java
  int updateForGrab(@Param("id") Long id, @Param("runnerId") Long runnerId, @Param("version") Integer version);
  ```

  对应 SQL：

  ```sql
  UPDATE order_task
  SET runner_id = #{runnerId}, status = 'ACCEPTED', version = version + 1
  WHERE id = #{id} AND status = 'PENDING' AND version = #{version}
  ```

  业务层先查询订单拿到 `version`，再调用该方法；返回值为 0 表示订单已被抢或版本已变化，应抛出 `new BizException(ResultCode.CONFLICT, "订单已被其他同学接单")`，最终返回 409。

### OrderStatus 合法流转

| 变更前 | 允许变更到 |
| --- | --- |
| `PENDING` | `ACCEPTED`、`CANCELLED` |
| `ACCEPTED` | `DELIVERING`、`CANCELLED` |
| `DELIVERING` | `DONE` |
| `DONE` | `REVIEWED` |
| `REVIEWED` | 无（终态） |
| `CANCELLED` | 无（终态） |

`OrderStatus.canTransfer(from, to)` 对上述规则返回 `true`，其余组合（包括参数为 `null`、`DELIVERING → CANCELLED`、`DONE → CANCELLED`）返回 `false`。因此只有 `PENDING` 或 `ACCEPTED` 状态的订单允许取消；当前实现了发布方取消接口，管理员取消接口未在本次范围内实现。

### 用户认证与权限实现

#### 登录认证流程

1. `POST /api/user/register` 注册账号；密码使用 `BCryptPasswordEncoder.encode` 后存入 `sys_user.password`，任何响应都不返回密码。
2. `POST /api/user/login` 按用户名查询用户，用 `BCryptPasswordEncoder.matches` 比对明文密码，并校验 `status=1`；成功后由 `JwtUtil.generateToken(userId, role)` 签发 JWT（HS256，载荷包含 `userId`、`role`，有效期取 `jwt.expire=86400000` 毫秒）。
3. 后续请求在请求头携带 `Authorization: Bearer <token>`。
4. `JwtInterceptor.preHandle` 读取并解析令牌：缺失、格式错误、签名错误或过期时，设置 HTTP 401 并直接写出 `Result.fail(401, message)`；校验成功后把 `userId`、`role` 写入 request attribute。
5. Controller 通过 `@RequestAttribute("userId")` 获取当前用户，不需要重复解析 token。
6. `OPTIONS` 预检请求不携带 `Authorization`，拦截器直接放行，保证前后端分离开发时的 CORS 预检可用。

#### 注册与跑腿员申请规则

- 注册时 `role` 可省略，省略时默认 `USER`；只允许 `USER` 或 `RUNNER`（忽略大小写后归一化）。传 `ADMIN` 或其他值统一返回 400：`role 仅允许 USER 或 RUNNER，禁止注册 ADMIN`。
- 用户名必须唯一：先通过 `SysUserMapper.selectByUsername` 校验，数据库 `uk_sys_user_username` 唯一索引兜底；重复时返回 409。
- 注册为 `USER` 时 `cert_status=0`；注册为 `RUNNER` 时直接视为已完成认证（`cert_status=2`），与种子账号 `runner01` 和“跑腿员均为已认证”的约定保持一致。若需要严格审核，可改为只允许注册 `USER`，或在注册为 `RUNNER` 时置为待审核。
- `POST /api/user/runner/apply` 仅允许 `USER` 调用（方法上有 `@RequireRole({"USER"})`），把 `cert_status` 从 `0` 或 `3` 置为 `1`（待审核）；审核中（`1`）重复提交返回 409，`RUNNER`/`ADMIN` 调用由拦截器返回 403。
- `PUT /api/user/profile` 只允许修改 `nickname`、`phone`、`avatar` 三个字段；DTO 不包含 `role`、`status`、`password`，因此即使请求体携带这些字段也不会被修改。
- 需要登录的接口若账号已被禁用（`status=0`），Service 层会再次校验状态并返回 403；登录接口同样拒绝禁用账号。

#### `@RequireRole` 的实现方式

`RequireRole` 注解定义在 `annotation/RequireRole.java`：

```java
@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
public @interface RequireRole {
    String[] value();
}
```

使用示例：

```java
@PostMapping("/runner/apply")
@RequireRole({"USER"})
public Result<UserVO> applyRunner(@RequestAttribute(JwtInterceptor.ATTR_USER_ID) Long userId) {
    return Result.ok(userService.applyRunner(userId));
}
```

校验逻辑放在 `JwtInterceptor` 中（而不是额外的 AOP 切面）：

1. JWT 解析成功后，从令牌中取出当前角色；拦截器运行的 `handler` 实际上是 `HandlerMethod`。
2. 先通过 `AnnotatedElementUtils.findMergedAnnotation(handlerMethod.getMethod(), RequireRole.class)` 读取方法上的注解；如果方法上没有，再读取 Controller 类上的 `@RequireRole`。因此方法级注解优先于类级注解，也支持类级统一限制（例如以后给 AdminController 整个类标注 `@RequireRole({"ADMIN"})`）。
3. 若当前角色不在注解的 `value()` 数组中，就设置 HTTP 403、Content-Type 为 JSON，并写出 `Result.fail(403, "没有操作权限")`，返回 `false` 终止请求。
4. 若没有 `@RequireRole` 注解，只要 JWT 有效即允许访问；若未登录，仍先返回 401。
5. 选择拦截器而不是 AOP 的原因是：JWT 解析和角色校验都在同一个 `preHandle` 中完成，不需要额外引入 `spring-boot-starter-aop`；同时 `HandlerMethod` 能直接拿到方法/类注解，逻辑简单且便于测试。后续如果角色校验逻辑变复杂（如需要查询数据库中的最新角色或权限），可以平滑迁移到 AOP 或 Spring Security。

`JwtInterceptorTest` 已覆盖：缺失/非法/过期 token 返回 401、合法 token 写入 request attribute、方法级与类级 `@RequireRole` 放行/拒绝（403）。

### 订单、轨迹与评价核心实现

- **任务类型**：当前 `task_type` 表没有启用/禁用状态列，因此“所有启用的任务类型”按全部已初始化类型处理，按 `sort_order` 升序返回；后续如需支持禁用类型，需在表中增加状态字段并调整 `TaskTypeMapper.selectEnabledList`。
- **状态流转与归属校验**：`OrderStatus.canTransfer` 统一判断合法流转；每个写方法都先校验当前用户状态，再按订单归属做权限判断：
  - 发布、取消、确认完成必须由订单发布者操作，且只有 `USER` / `RUNNER` 可以发单；
  - 接单大厅对所有登录用户开放（排除自己发布的订单）；抢单、开始配送、我接的单要求 `role=RUNNER` 且 `cert_status=2`；开始配送还必须是当前 `runner_id`；
  - 抢单不能抢自己发布的订单；
  - 评价必须由订单发布者或当前接单跑腿员提交。
- **事务与并发**：发布、取消、确认完成、抢单、开始配送、提交评价均标注 `@Transactional`；状态写事务使用 `READ_COMMITTED` 隔离级别，保证加锁后的普通查询读到最新已提交数据。取消、确认完成、开始配送、提交评价会先用 `selectByIdForUpdate`（`SELECT ... FOR UPDATE`）锁定订单行，串行化同一订单的状态变更；抢单使用 `updateForGrab` 乐观锁（`WHERE id=? AND status='PENDING' AND version=?`），影响 0 行时返回 409“手慢了已被抢”。信用分通过 `GREATEST(0, credit_score + delta)` 原子更新，避免并发覆盖。
- **轨迹写入**：所有订单状态变更都调用 `OrderTrackService.recordTrack(orderId, from, to, desc)`。方法内部用 `OrderStatus.canTransfer` 再次校验流转（创建订单时 `from=null`，只允许到 `PENDING`），并从当前 HTTP 请求的 `userId` attribute 读取操作人写入 `operator_id`；没有 Web 上下文时操作人为 `null`。
- **轨迹描述约定**：`创建`、`抢单成功`、`开始配送`、`确认完成`、`双方评价完成`、`取消订单`（已接单订单取消时追加“（已接单）：原因”）。
- **评价规则**：仅 `DONE` 状态可评价；发布方评价固定为 `USER_TO_RUNNER`，接单方评价固定为 `RUNNER_TO_USER`；同一订单同一评价人只能评价一次（业务校验 + `uk_review_order_reviewer` 唯一索引兜底）；被评价人信用分按 `score - 3` 调整（最低为 0）；当订单存在两条评价（双方均完成）时，订单在同一事务中变为 `REVIEWED` 并写入轨迹。
- **分页**：接单大厅、我发布的、我接的单均返回 `Result<PageResult<...>>`；`pageNum` 默认 1、`pageSize` 默认 10、最大 100，`offset = (pageNum - 1) * pageSize`。
- **大厅与详情**：大厅只查 `PENDING` 且排除自己的发布单，支持 `task_type_id` 过滤与 `sortBy=reward|time`、`sortOrder=asc|desc` 排序；列表返回 `OrderListVO`（不含联系方式、备注、轨迹），详情返回 `OrderDetailVO` 且仅发布方、接单方和管理员可见。

### 管理员与统计模块实现说明

- **统一鉴权**：`AdminUserController`、`RunnerAuditController`、`AdminOrderController`、`StatsController` 均在类上标注 `@RequireRole({"ADMIN"})`，由 `JwtInterceptor` 在进入 Controller 前统一校验；无 token 返回 401，非 `ADMIN` 返回 403。
- **用户管理**：用户列表支持 `role` 精确筛选和 `username` 关键字模糊筛选；状态只接受 0/1，禁止管理员禁用自己；角色只接受 `USER` / `RUNNER` / `ADMIN`，禁止管理员修改自己的 `ADMIN` 角色。调整角色时同步维护认证状态：`RUNNER → cert_status=2`，`USER` / `ADMIN → cert_status=0`。状态与角色变更前通过 `SysUserMapper.selectByIdForUpdate` 加行锁。
- **跑腿员审核**：待审核列表查询 `cert_status=1`；`pass=true` 时在同一事务中把 `role` 设为 `RUNNER`、`cert_status` 设为 `2`；`pass=false` 时把 `role` 设为 `USER`、`cert_status` 设为 `3`；只有待审核用户可审核，否则返回 409。
- **管理员订单总览**：支持 `status` 与 `create_time` 范围筛选；`startTime` / `endTime` 支持 `yyyy-MM-dd HH:mm:ss`、ISO-8601 或 `yyyy-MM-dd`，只传日期时 start 取当天 00:00:00、end 取当天 23:59:59；分页返回 `PageResult<OrderListVO>`。
- **统计口径**：总用户数为全部账号；跑腿员数为 `role=RUNNER AND cert_status=2 AND status=1`；今日订单按数据库当日 `create_time` 统计；完成率为 `(DONE + REVIEWED) / 总订单数`，保留 4 位小数；平台交易额为 `DONE` / `REVIEWED` 订单的 `reward` 合计；任务类型占比以 `task_type` 左连接 `order_task` 统计（包含 0 单类型）；每日订单按 `DATE(create_time)` 分组并由 Service 补齐日期；跑腿员排行按 `runner_id` 分组统计当前 `role=RUNNER` 的接单总量（包含各状态订单）。
- **JWT 与角色变更**：JWT 中携带签发时的角色，管理员调整角色或审核通过后，用户需要重新登录获取新 token 才能使用新角色权限；旧 token 到期前仍按旧角色解析。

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
| `401` | 未登录 | 缺少、无效或已过期的 JWT（由 `JwtInterceptor` 返回） |
| `403` | 无操作权限 | 已登录但角色、账号状态或数据归属不满足要求（由 `JwtInterceptor` 或 Service 返回） |
| `404` | 资源不存在 | 订单、用户等资源不存在 |
| `405` | 请求方法不支持 | 例如用 GET 请求只支持 POST 的登录接口 |
| `409` | 数据状态冲突 | 例如订单已被接单、状态不允许当前操作 |
| `500` | 服务器内部错误 | 未预期的服务端异常 |

约定：HTTP 状态码与响应体中的 `code` 保持一致。`GlobalExceptionHandler` 已实现统一异常处理：`BizException` 转换为 `Result.fail(code, message)`，请求体解析失败返回 400，请求方法不支持返回 405，未预期异常转换为 `Result.fail(ResultCode.INTERNAL_ERROR)`；拦截器产生的 401 与 403 也直接写出相同结构的 `Result`。

前端 `frontend/src/utils/request.js` 已按此约定统一处理响应：`code !== 200` 提示并 reject；HTTP 401 清理登录态并跳转 `/login`；HTTP 403 提示无权限；其他错误展示后端 `message`。接口函数保留完整响应对象，业务代码通过 `res.data` 读取业务数据。

### 工厂方法与使用示例

`Result` 提供以下静态方法：

- `Result.ok()`：成功且无数据（code=200）
- `Result.ok(data)`：成功并携带数据（code=200）
- `Result.ok(message, data)`：成功、自定义提示信息并携带数据
- `Result.fail()`：默认失败响应（code=500，message=“服务器内部错误”）
- `Result.fail(message)`：使用 500 状态码和自定义提示信息
- `Result.fail(code, message)`：使用自定义状态码和提示信息，`data` 固定为 `null`
- `Result.fail(ResultCode)`：使用预定义状态码和默认提示信息
- `Result.fail(ResultCode, message)`：使用预定义状态码和自定义提示信息

```java
// 用法示意
Result<Long> published = Result.ok(1001L);
Result<Void> notFound = Result.fail(ResultCode.NOT_FOUND);
throw new BizException(ResultCode.CONFLICT, "订单已被其他同学接单");
```

`BizException` 还提供 `BizException(String message)`（默认 400）、`BizException(int code, String message)`、`BizException(ResultCode)` 等构造方法。`GlobalExceptionHandler` 捕获 `BizException` 时保留其 `code` 和 `message`；捕获其他 `Exception` 时记录错误日志并返回 500，不向客户端暴露内部异常细节。

成功响应（以登录为例）：

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "token": "<jwt-token>",
    "tokenType": "Bearer",
    "user": {
      "id": 2,
      "username": "student",
      "nickname": "示例学生",
      "role": "USER",
      "certStatus": 0,
      "creditScore": 100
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

### 分页数据结构（PageResult<T>）

列表接口的 `data` 统一采用以下结构：

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "total": 0,
    "list": [],
    "pageNum": 1,
    "pageSize": 10
  }
}
```

对应 `PageResult<T>` 的四个字段：`pageNum` 从 1 开始，默认 `pageNum=1`、`pageSize=10`，`pageSize` 最大 100；`total` 为总记录数，`list` 为当前页数据数组。

## 前端业务页面与接口调用

前端采用 Vue 3 + Vite + Element Plus + Pinia + Vue Router + Axios + ECharts。用户端已实现任务大厅、发单、订单详情/轨迹/评价和我的订单；管理端使用独立的侧边菜单布局，已实现数据看板、用户管理、跑腿员审核和订单总览。所有页面均通过 `src/utils/request.js` 的统一 Axios 实例访问后端，并按统一响应结构读取 `code`、`message`、`data`。

### Element Plus、图标与构建

- `vite.config.js` 的 `plugins` 使用 `unplugin-auto-import` 与 `unplugin-vue-components`，并配置 `ElementPlusResolver()`，Element Plus 组件和 API 在编译时按需自动引入；因此不执行全量 `app.use(ElementPlus)`，以满足按需引入要求。
- `@element-plus/icons-vue` 在 `main.js` 中遍历后使用 `app.component` 全局注册，模板中可直接使用 `<House />`、`<User />`、`<Location />`、`<Search />` 等图标组件。
- `main.js` 引入 `element-plus/es/components/message/style/css` 与 `element-plus/es/components/message-box/style/css`，用于 `ElMessage`、`ElMessageBox`；其他组件样式由按需插件自动加载。
- `App.vue` 使用 `el-config-provider` 设置 Element Plus 中文 locale（`zh-cn`）。
- `main.js` 依次安装 `createPinia()` 与 `router`，保证全局路由守卫可以使用用户 Store。
- 数据看板使用 `echarts/core` 模块化引入 `PieChart`、`LineChart`、`BarChart` 以及 Grid、Legend、Title、Tooltip、CanvasRenderer，并在组件卸载时移除 resize 监听和释放图表实例。

### 请求封装与统一响应

`frontend/src/utils/request.js` 创建 Axios 实例：

- `baseURL` 为空字符串 `''`，`timeout` 为 `10000`（10 秒）；接口模块使用完整的 `/api/...` 路径，由 Vite 代理转发到后端。
- 请求拦截器从 `localStorage` 读取 `token`，存在时添加请求头 `Authorization: Bearer <token>`。
- 响应成功时校验后端统一结构 `{ code, message, data }`：`code !== 200` 使用 `ElMessage.error` 提示并 `Promise.reject`；成功时保留完整响应对象，业务代码通过 `res.data` 取业务数据。HTTP 状态码与业务码保持一致。
- HTTP `401`：清除 `localStorage` 中的 `token`、`userInfo`、`role`，提示错误，并通过整页跳转 `/login`（已在登录页时不重复刷新，确保 Pinia 内存登录态被重置）。
- HTTP `403`：统一提示“无权限执行该操作”。
- 其他 HTTP 错误优先展示后端 `message`；无响应或超时时提示网络/超时信息。
- 所有 API 函数都返回 Promise，解析结果为统一响应对象；页面统一使用 `res.data`，不会丢失响应状态码、提示信息和数据。

### 用户状态（Pinia）

`frontend/src/stores/user.js` 定义 `useUserStore`：

| 类型 | 名称 | 说明 |
| --- | --- | --- |
| state | `token` | 登录令牌，初始化时从 localStorage 的 `token` 读取 |
| state | `userInfo` | 用户信息对象，初始化时从 localStorage 的 `userInfo` JSON 读取 |
| state | `role` | 当前角色（`USER` / `RUNNER` / `ADMIN`），初始化时从 localStorage 的 `role` 读取 |
| getter | `isLoggedIn`、`isAdmin`、`displayName` | 登录态、管理员判断、头像下拉显示名称 |
| action | `login(loginForm)` | 调用登录接口，保存 token、用户信息和角色并持久化 |
| action | `getUserInfo()` | 调用 `/api/user/info` 刷新用户信息、角色并持久化 |
| action | `logout()` | 清空内存状态及 localStorage 中 `token`、`userInfo`、`role` |

### 前端接口模块

| 模块 | 导出函数与对应后端接口 |
| --- | --- |
| `api/user.js` | `login(data)` → `POST /api/user/login`；`register(data)` → `POST /api/user/register`；`getInfo()` → `GET /api/user/info`；`applyRunner()` → `POST /api/user/runner/apply`；`updateProfile(data)` → `PUT /api/user/profile` |
| `api/taskType.js` | `getTaskTypeList()` → `GET /api/task-type/list` |
| `api/order.js` | `getHallOrders(params)` → `GET /api/order/hall`；`publishOrder(data)` → `POST /api/order`；`getOrderDetail(id)` → `GET /api/order/{id}`；`cancelOrder(id, data)` → `PUT /api/order/{id}/cancel`；`confirmOrder(id)` → `PUT /api/order/{id}/confirm`；`grabOrder(id)` → `PUT /api/order/{id}/grab`；`deliverOrder(id)` → `PUT /api/order/{id}/deliver`；`getMyPublishedOrders(params)` → `GET /api/order/my-published`；`getMyTakenOrders(params)` → `GET /api/order/my-taken` |
| `api/review.js` | `submitReview(data)` → `POST /api/review`；`getOrderReviews(orderId)` → `GET /api/review/order/{id}` |
| `api/admin.js` | `getAdminUsers(params)` → `GET /api/admin/user/list`；`updateUserStatus(id, data)` → `PUT /api/admin/user/{id}/status`；`updateUserRole(id, data)` → `PUT /api/admin/user/{id}/role`；`getPendingRunners()` → `GET /api/admin/runner/pending`；`auditRunner(id, data)` → `PUT /api/admin/runner/{id}/cert`；`getAdminOrders(params)` → `GET /api/admin/order/list`；`getStatsOverview()` → `GET /api/admin/stats/overview`；`getTaskTypeDistribution()` → `GET /api/admin/stats/task-type-dist`；`getDailyOrders(days)` → `GET /api/admin/stats/daily-orders`；`getRunnerRank(limit)` → `GET /api/admin/stats/runner-rank` |

`utils/dict.js` 集中维护角色、认证状态、账号状态和订单状态的显示名称与 `el-tag` 配色，供任务大厅、我的订单、订单详情和管理端表格复用。

### 页面功能

| 页面/组件 | 实现要点 |
| --- | --- |
| `views/Hall.vue` | 任务类型 Tab（来自 `GET /api/task-type/list`，含“全部”）+“最新发布/报酬最高”排序 + 任务卡片列表 + `el-pagination`；支持 `task_type_id`、`sortBy`（`reward` / `time`）、`sortOrder=desc`、分页参数。已认证跑腿员点击“抢单”调用 `PUT /api/order/{id}/grab`，成功后 `ElMessage` 提示并刷新列表；未认证的普通用户/非跑腿员点击“抢单”会收到“先申请成为跑腿员”的提示，页面顶部提供申请入口并可调用 `applyRunner`。 |
| `views/Publish.vue` | `el-form`：任务类型下拉、取件地址、送达地址、报酬、期望完成时间（`el-date-picker`，提交格式 `yyyy-MM-dd HH:mm:ss`）、联系方式、备注；包含必填、长度、报酬 > 0、期望时间晚于当前时间等校验。提交调用 `POST /api/order`，成功后跳转 `/my?tab=published`（我的发布）。 |
| `views/OrderDetail.vue` | 展示订单信息、联系方式、`el-descriptions` 和 `el-timeline` 轨迹（`order_track` 的时间、描述、前后状态与操作人）。根据当前用户身份、角色和订单状态计算按钮：发布方且角色为 `USER`/`RUNNER`、状态 `PENDING`/`ACCEPTED` 可取消（`ACCEPTED` 取消时弹出原因输入框）；当前接单的已认证跑腿员且状态 `ACCEPTED` 可开始配送；发布方且状态 `DELIVERING` 可确认完成；订单 `DONE` 且当前用户为参与者且尚未评价时显示“去评价”。每次操作成功后刷新订单与评价；下方展示 `GET /api/review/order/{id}` 返回的双向评价。 |
| `views/MyOrders.vue` | “我发布的 / 我接的单”两个 Tab + `el-table` 列表 + 状态筛选 + `el-pagination`；状态使用颜色区分的 `el-tag`（待接单、已接单、配送中、待评价、已评价、已取消）。普通用户访问“我接的单”时不调用受限制接口而是展示认证提示；已认证跑腿员调用 `GET /api/order/my-taken`，发布列表调用 `GET /api/order/my-published`；点击“查看详情”进入订单详情。 |
| `components/ReviewDialog.vue` | `el-dialog` 内使用 `el-rate` 选择 1–5 星、`el-input` 文本域填写选填评价（最多 500 字）；提交调用 `POST /api/review`（`order_id`、`score`、`content`），成功后关闭弹窗并触发 `submitted` 事件，订单详情页收到事件后刷新订单与评价。 |
| `views/admin/Dashboard.vue` | 调用 `/api/admin/stats/overview`、`task-type-dist`、`daily-orders?days=7`、`runner-rank?limit=10`；顶部指标卡展示总用户数、跑腿员数、今日订单、待接单数、完成率、平台交易额，ECharts 绘制任务类型饼图、近 7 天订单量折线图、跑腿员接单排行柱状图；支持窗口 resize 和实例销毁。 |
| `views/admin/UserManage.vue` | 按用户名关键字和角色查询管理员用户分页列表；`el-table` 展示角色、认证状态、信用分和账号状态标签；支持启用/禁用（确认框）和调整角色（弹窗选择 `USER`/`RUNNER`/`ADMIN`），无法操作当前登录管理员自己的状态/角色。 |
| `views/admin/RunnerAudit.vue` | 加载待审核跑腿员列表（`GET /api/admin/runner/pending`），通过/驳回需确认，分别调用 `PUT /api/admin/runner/{id}/cert`（`pass=true/false`），成功后刷新待审核列表。 |
| `views/admin/OrderOverview.vue` | 全平台订单分页列表，支持状态、创建时间日期范围（`startTime`/`endTime`，`yyyy-MM-dd`）筛选；展示发布者、接单跑腿员、报酬、状态标签和下单时间，可跳转订单详情。 |

### 路由与权限守卫

| 路径 | 布局/页面组件 | 访问控制 | 状态 |
| --- | --- | --- | --- |
| `/login`、`/register` | `views/Login.vue`、`views/Register.vue` | 公开；已登录用户按角色重定向 | 已实现 |
| `/` | 重定向到 `/hall` | 需登录 | — |
| `/hall` | 用户端 `Layout` + `views/Hall.vue` | 任意登录用户可浏览；抢单需已认证跑腿员 | 已实现 |
| `/publish` | `Layout` + `views/Publish.vue` | 需登录（发单接口要求 `USER`/`RUNNER`） | 已实现 |
| `/order/:id` | `Layout` + `views/OrderDetail.vue` | 需登录；接口仅发布方/接单方/管理员可查看 | 已实现 |
| `/my` | `Layout` + `views/MyOrders.vue` | 需登录 | 已实现 |
| `/admin` | 管理端 `AdminLayout`，重定向到 `/admin/dashboard` | 需登录且 `role === 'ADMIN'` | — |
| `/admin/dashboard` | `AdminLayout` + `views/admin/Dashboard.vue` | 需登录且 `role === 'ADMIN'` | 已实现 |
| `/admin/users` | `AdminLayout` + `views/admin/UserManage.vue` | 需登录且 `role === 'ADMIN'` | 已实现 |
| `/admin/runner-audit` | `AdminLayout` + `views/admin/RunnerAudit.vue` | 需登录且 `role === 'ADMIN'` | 已实现 |
| `/admin/orders` | `AdminLayout` + `views/admin/OrderOverview.vue` | 需登录且 `role === 'ADMIN'` | 已实现 |
| 未匹配路径 | 重定向到 `/hall` | 由守卫决定是否跳转登录 | — |

全局前置守卫逻辑：

1. Store/localStorage 中没有 token 时，仅允许访问 `meta.public` 的 `/login`、`/register`，其余路径重定向到 `/login`。
2. 已登录用户访问 `/login` 或 `/register` 时，`ADMIN` 重定向到 `/admin/dashboard`，其他角色重定向到 `/hall`。
3. 访问 `/admin` 或 `/admin/*`（以及声明了 `meta.requiresAdmin` 的路由）时，若 `userStore.role !== 'ADMIN'`，重定向到首页 `/hall`；校验同时覆盖 `meta.requiresAdmin` 与路径前缀。
4. 登录成功后：`ADMIN` 跳转 `/admin/dashboard`，`USER` / `RUNNER` 跳转 `/hall`。
5. `router.afterEach` 根据 `meta.title` 设置浏览器标签标题。

布局说明：

- 用户端 `layouts/Layout.vue` 顶部导航包含 Logo、任务大厅、发单、我的订单和管理后台（仅 `ADMIN` 显示，跳转 `/admin/dashboard`）；用户头像下拉包含“个人信息”“申请跑腿员”“退出”。个人信息弹窗展示用户名、昵称、手机号、角色、认证状态、信用分和账号状态。
- 管理端 `layouts/AdminLayout.vue` 使用左侧菜单（数据看板、用户管理、跑腿员审核、订单总览），顶部显示当前页面标题和管理员信息，提供“返回前台”和“退出登录”；管理端子页面不再嵌套用户端顶部导航。

### 页面接入说明

- 任务大厅权限调整：为支持“非跑腿员/未认证用户浏览大厅并在抢单时提示申请”，`GET /api/order/hall` 现在允许所有登录用户访问，但仍只返回 `PENDING` 且排除自己的发布单，且不包含联系方式和备注；`PUT /api/order/{id}/grab`、开始配送和我接的单仍严格限制为已认证跑腿员。
- 订单详情中的所有操作按钮都经过“当前用户身份 + 角色/认证 + 订单状态”多重判断，最终由后端事务与 `OrderStatus.canTransfer` 再次校验，前端不替代后端权限判断。
- 我的订单对非认证用户隐藏“我接的单”的接口调用，避免触发无权限错误；发布列表与接单列表均支持分页和状态筛选。
- `updateProfile` API 已提供，个人资料编辑界面尚未接入；当前“个人信息”以弹窗展示为主。
- 接口的请求参数、权限、返回字段和错误码详见下一节“系统接口设计与实现清单”。

## 系统接口设计与实现清单
> 本节记录系统当前已实现的全部接口。认证与用户（`/api/user/**`）、任务类型（`/api/task-type/**`）、订单（`/api/order/**`）、评价（`/api/review/**`）、管理端用户/审核/订单（`/api/admin/user/**`、`/api/admin/runner/**`、`/api/admin/order/**`）和数据统计（`/api/admin/stats/**`）均已实现。接口路径、角色、订单状态和字段命名均与 `sql/init.sql`、`OrderStatus` 枚举保持一致。

### 通用约定

- **Base URL**：`http://localhost:8080/api`
- **数据格式**：请求体和响应体均为 `application/json; charset=UTF-8`。
- **统一响应格式**：所有接口返回 `{"code": 业务码, "message": 提示信息, "data": 数据}`；HTTP 状态码与业务码一致（200/400/401/403/404/405/409/500）。
- **鉴权方式**：公开接口只有 `/api/user/login`、`/api/user/register`；其余 `/api/**` 接口都需要登录，并在请求头携带 `Authorization: Bearer <token>`。`JwtInterceptor` 对缺失、非法或过期的 token 返回 401，`@RequireRole` 越权返回 403。
- **管理员鉴权**：`AdminUserController`、`RunnerAuditController`、`AdminOrderController`、`StatsController` 均在类上标注 `@RequireRole({"ADMIN"})`，这些 Controller 下的所有接口都要求管理员角色。
- **分页参数**：分页查询使用 `pageNum`（默认 1）和 `pageSize`（默认 10，最大 100）；返回 `data` 为 `PageResult`，字段为 `total`、`list`、`pageNum`、`pageSize`。
- **时间与金额**：请求和响应中的 `LocalDateTime` 统一为 `yyyy-MM-dd HH:mm:ss`（Asia/Shanghai），请求同时兼容 ISO-8601；赏金单位为元，最多两位小数。
- **角色**：
  - `USER` 普通用户：可浏览接单大厅、发布订单、取消自己发布的 `PENDING`/`ACCEPTED` 订单、确认完成、评价跑腿员，也可通过 `/api/user/runner/apply` 申请成为跑腿员（未通过认证时抢单会被前端提示先申请）；
  - `RUNNER` 跑腿员：已通过认证；可发布订单，还可浏览接单大厅、抢单、开始配送、查看我接的单、评价发布者；
  - `ADMIN` 管理员：管理用户、审核跑腿员认证、查看全平台订单与统计数据；不参与发布、接单和评价；管理员只能由已有管理员维护，注册接口禁止创建，也不提供管理员取消订单接口。
- **认证状态**：`cert_status` 为 `0` 未认证、`1` 待审核、`2` 已通过、`3` 已驳回。注册为 `USER` 时默认为 `0`；注册为 `RUNNER` 时直接视为已认证（`2`）；`USER` 提交跑腿员申请后变为 `1`。接单相关接口要求 `role=RUNNER` 且 `cert_status=2` 且账号状态正常。
- **数据归属**：用户/订单业务的所有写操作都校验“只能操作自己的数据”；订单详情仅发布方、接单方和管理员可见；列表接口只返回当前用户自己的订单（大厅为待接单且排除自己的发布单）。管理端接口按 `ADMIN` 角色统一鉴权，不按数据归属限制。
- **权限列说明**：“登录”表示任意已登录用户；括号内为额外校验；“管理员”表示已登录且 token 中角色为 `ADMIN`。

### 枚举与数据字典

| 名称 | 取值 | 说明 |
| --- | --- | --- |
| 用户角色 | `USER`、`RUNNER`、`ADMIN` | 普通用户、跑腿员、管理员 |
| 跑腿员认证状态 | `0`、`1`、`2`、`3` | 未认证、待审核、已通过、已驳回 |
| 账号状态 | `1`、`0` | 正常、禁用 |
| 任务类型 | `1`–`6` | 取快递、代买、代送文件、打印、排队、其他 |
| 订单状态 | `PENDING`、`ACCEPTED`、`DELIVERING`、`DONE`、`REVIEWED`、`CANCELLED` | 待接单、已接单、配送中、已完成待评价、已评价、已取消 |
| 评价方向 | `USER_TO_RUNNER`、`RUNNER_TO_USER` | 发布者评跑腿员、跑腿员评发布者 |

### 订单状态流转与业务规则

状态流转（由 `OrderStatus.canTransfer(from, to)` 校验，所有状态变更都写入 `order_track`）：

- 创建：无 → `PENDING`，`POST /api/order`，轨迹描述“创建”
- 抢单：`PENDING → ACCEPTED`，`PUT /api/order/{id}/grab`，乐观锁；失败返回“手慢了已被抢”
- 开始配送：`ACCEPTED → DELIVERING`，`PUT /api/order/{id}/deliver`，仅当前接单跑腿员
- 确认完成：`DELIVERING → DONE`，`PUT /api/order/{id}/confirm`，仅发布方
- 评价完成：双方都提交评价后 `DONE → REVIEWED`，由评价接口自动完成并写入轨迹
- 发布方取消：`PENDING → CANCELLED`（无需说明）或 `ACCEPTED → CANCELLED`（必须填写取消说明），`PUT /api/order/{id}/cancel`

业务规则：

1. 所有登录用户都可以浏览接单大厅（非认证用户只能查看，抢单时前端提示先申请跑腿员）；`USER` 和 `RUNNER` 都可以发布订单；只有 `role=RUNNER`、`cert_status=2`、`status=1` 的已认证跑腿员可以抢单、开始配送和访问“我接的单”。
2. 所有用户/订单写操作都校验数据归属：发布、取消、确认完成只能由订单发布者操作；开始配送只能由当前 `runner_id` 操作；抢单不能抢自己发布的订单；评价只能由发布者和当前接单跑腿员提交；非归属用户返回 403。
3. 接单大厅只返回 `PENDING` 且 `publisher_id != 当前用户` 的订单，支持 `task_type_id` 筛选以及按赏金/时间排序（`sortBy=reward|time`，`sortOrder=asc|desc`，默认按时间倒序）；返回 `PageResult<OrderListVO>`，不包含联系方式和备注。
4. 抢单调用 `OrderTaskMapper.updateForGrab(id, runnerId, version)`；SQL 条件为 `WHERE id=? AND status='PENDING' AND version=?`，影响行数为 0 时抛出 `BizException(409, "手慢了已被抢")`；成功时写入 `runner_id`、`version+1` 并写入 `PENDING → ACCEPTED` 轨迹。
5. 取消订单仅在 `PENDING` 或 `ACCEPTED` 状态允许：`PENDING` 由发布方直接取消；`ACCEPTED` 取消必须提供非空说明（请求体 `reason`，也支持查询参数 `?reason=...`），说明会写入轨迹；`DELIVERING`、`DONE`、`REVIEWED`、`CANCELLED` 不可取消。
6. 订单详情（包含按时间正序的轨迹列表）仅发布方、接单方和管理员可见；列表返回 `OrderListVO`，详情返回 `OrderDetailVO`。
7. 评价仅在订单为 `DONE` 时允许：发布方评价固定为 `USER_TO_RUNNER`，接单方评价固定为 `RUNNER_TO_USER`；同一订单同一评价人只能评价一次（业务校验 + `uk_review_order_reviewer` 唯一索引兜底）；被评人信用分增加 `score - 3`（最低为 0）；双方均评价后订单变为 `REVIEWED` 并写入“双方评价完成”轨迹。
8. 取消、确认完成、开始配送、提交评价会在事务内先通过 `SELECT ... FOR UPDATE` 锁定订单行，再进行状态与归属校验；抢单使用乐观锁；所有状态变更与轨迹写入必须在同一事务内完成。
9. 管理员可以启用/禁用用户、调整用户角色、审核跑腿员认证、查看全平台订单和统计数据；管理员不能禁用自己的账号，也不能修改自己的 `ADMIN` 角色。
10. 待审核（`cert_status=1`）的用户不能再次提交认证申请；被驳回（`cert_status=3`）的普通用户可以重新申请；审核通过后角色变为 `RUNNER`、`cert_status=2`，驳回后角色为 `USER`、`cert_status=3`。
11. 管理员调整角色时会同步认证状态：设为 `RUNNER` 时 `cert_status=2`，设为 `USER` 或 `ADMIN` 时 `cert_status=0`。JWT 中携带签发时的角色，角色调整或审核通过后需要重新登录获取新 token 才能使用新角色权限。

### 1. 认证与用户（已实现）

| 方法 | 路径 | 权限 | 说明 | 请求 | 主要返回数据 |
| --- | --- | --- | --- | --- | --- |
| POST | `/api/user/register` | 公开 | 注册账号；`role` 仅允许 `USER` 或 `RUNNER`，缺省为 `USER`，传 `ADMIN` 返回 400；用户名重复返回 409 | Body：`username`、`password`、`nickname`、`phone`、`role` | 用户 `UserVO`（不返回密码） |
| POST | `/api/user/login` | 公开 | 校验用户名、BCrypt 密码与账号状态，签发 JWT；用户名/密码错误返回 401，账号禁用返回 403 | Body：`username`、`password` | `token`、`tokenType`（固定 `Bearer`）、`user`（`UserVO`） |
| GET | `/api/user/info` | 登录 | 查询当前登录用户信息 | 无 | 当前用户 `UserVO` |
| PUT | `/api/user/profile` | 登录 | 修改昵称、手机号、头像；只更新请求中非 `null` 的字段 | Body：`nickname`、`phone`、`avatar`（至少提供一项） | 更新后的用户 `UserVO` |
| POST | `/api/user/runner/apply` | 登录（`@RequireRole({"USER"})`） | 普通用户申请成为跑腿员：`cert_status` 由 0 或 3 置为 1（待审核）；审核中重复申请返回 409，非 `USER` 返回 403 | 无 | 更新后的用户 `UserVO` |

`UserVO` 字段：`id`、`username`、`nickname`、`phone`、`avatar`、`role`、`certStatus`、`creditScore`、`status`、`createTime`；任何接口都不返回 `password`。

说明：

- 注册为 `USER` 时 `cert_status=0`；注册为 `RUNNER` 时直接视为已认证（`cert_status=2`）。`USER` 提交跑腿员申请后角色保持 `USER`、`cert_status=1`，管理员审核通过后升级为 `RUNNER`、`cert_status=2`（审核接口见“管理员-跑腿员审核”）。
- 注册接口的 `role` 缺省为 `USER`；传 `ADMIN` 或其他值统一返回 400。
- 密码只保存 BCrypt 密文；`PUT /api/user/profile` 的 DTO 不包含 `role`、`status`、`password`，不能被用于提权。
- JWT 为无状态令牌，退出登录由前端清除本地令牌；当前不提供服务端登出/刷新接口。
- 管理员调整角色或审核通过后，原 token 中仍携带旧角色，新角色权限需要重新登录后生效；旧角色权限在 token 过期前仍按旧角色解析。

### 2. 任务类型（已实现）

| 方法 | 路径 | 权限 | 说明 | 请求 | 主要返回数据 |
| --- | --- | --- | --- | --- | --- |
| GET | `/api/task-type/list` | 登录 | 查询所有启用的任务类型，按 `sort_order`、`id` 升序 | 无 | 数组：`id`、`name`、`icon`、`sortOrder`、`createTime` |

说明：当前 `task_type` 表没有启用状态字段，因此所有任务类型都视为启用；初始化脚本预置了取快递、代买、代送文件、打印、排队、其他 6 类。

### 3. 订单（已实现）

| 方法 | 路径 | 权限 | 说明 | 请求 | 主要返回数据 |
| --- | --- | --- | --- | --- | --- |
| POST | `/api/order`（也兼容 `/api/order/`） | 登录（`@RequireRole({"USER", "RUNNER"})`） | 发布任务：初始状态 `PENDING`，写入“创建”轨迹 | Body：`task_type_id`、`reward`、`pickup_addr`、`delivery_addr`、`expect_time`、`remark`、`contact`（同时兼容 camelCase） | `OrderDetailVO`（含轨迹） |
| GET | `/api/order/my-published` | 登录（`USER` / `RUNNER`） | 我发布的订单分页列表，可按状态筛选，按 `create_time`、`id` 倒序 | Query：`pageNum`、`pageSize`、`status`（可选） | `PageResult<OrderListVO>` |
| PUT | `/api/order/{id}/cancel` | 登录（发布者；`USER` / `RUNNER`） | 取消订单：`PENDING` 可直接取消；`ACCEPTED` 必须填写取消说明；写入轨迹 | Path：`id`；Body（可选）：`{"reason":"..."}`；`ACCEPTED` 时必填，也支持 `?reason=...` | `OrderDetailVO` |
| PUT | `/api/order/{id}/confirm` | 登录（发布者；`USER` / `RUNNER`） | 确认完成：`DELIVERING → DONE`，写入“确认完成”轨迹 | Path：`id` | `OrderDetailVO` |
| GET | `/api/order/hall` | 登录（任意登录用户；抢单仍要求已认证跑腿员） | 接单大厅：仅 `PENDING`、排除自己发布的订单；支持任务类型筛选和按赏金/时间排序 | Query：`pageNum`、`pageSize`、`task_type_id`（可选）、`sortBy`（`reward` / `time`，默认 `time`）、`sortOrder`（`asc` / `desc`，默认 `desc`） | `PageResult<OrderListVO>` |
| PUT | `/api/order/{id}/grab` | 登录（已认证跑腿员；`@RequireRole({"RUNNER"})`） | 抢单：`PENDING → ACCEPTED`，调用乐观锁 `updateForGrab`；失败返回 409“手慢了已被抢”并写入“抢单成功”轨迹 | Path：`id` | `OrderDetailVO` |
| PUT | `/api/order/{id}/deliver` | 登录（当前接单跑腿员；`@RequireRole({"RUNNER"})`） | 开始配送：`ACCEPTED → DELIVERING`，写入“开始配送”轨迹；非当前 `runner_id` 返回 403 | Path：`id` | `OrderDetailVO` |
| GET | `/api/order/my-taken` | 登录（已认证跑腿员；`@RequireRole({"RUNNER"})`） | 我接的单分页列表，可按状态筛选，按 `create_time`、`id` 倒序 | Query：`pageNum`、`pageSize`、`status`（可选） | `PageResult<OrderListVO>` |
| GET | `/api/order/{id}` | 登录（发布方 / 接单方 / 管理员） | 订单详情，包含按时间正序的 `order_track` 轨迹列表；无权限返回 403 | Path：`id` | `OrderDetailVO` |

发布订单请求体字段（同时兼容 snake_case 与 camelCase 字段名）：

| 字段 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| `task_type_id`（或 `taskTypeId`） | number | 是 | 任务类型 ID，必须存在于 `task_type` 表 |
| `reward` | number | 是 | 赏金，必须大于 0、最多两位小数、最大 99999999.99，单位元 |
| `pickup_addr`（或 `pickupAddr`） | string | 是 | 取件/购买/办理地点，最多 255 字符 |
| `delivery_addr`（或 `deliveryAddr`） | string | 是 | 送达地点，最多 255 字符 |
| `expect_time`（或 `expectTime`） | string | 是 | 期望完成时间，`yyyy-MM-dd HH:mm:ss` 或 ISO-8601，必须晚于当前时间 |
| `remark` | string | 否 | 备注，最多 500 字符 |
| `contact` | string | 是 | 联系方式，最多 50 字符 |

返回数据说明：

- **`OrderListVO`**：`id`、`orderNo`、`taskTypeId`、`taskTypeName`、`publisherId`、`publisherNickname`、`runnerId`、`runnerNickname`、`reward`、`pickupAddr`、`deliveryAddr`、`expectTime`、`status`、`version`、`createTime`、`updateTime`。
- **`OrderDetailVO`**：在 `OrderListVO` 基础上增加 `remark`、`contact`、`tracks`（`OrderTrackVO` 列表，按时间正序）。
- **`OrderTrackVO`**：`id`、`fromStatus`、`toStatus`、`operatorId`、`description`、`createTime`。
- 大厅和列表接口只返回摘要，不包含 `contact`、`remark` 和轨迹；只有通过详情接口的可见性校验才返回这些字段。
- 取消已接单订单未提供说明返回 400；取消 `DELIVERING` 及之后状态的订单返回 409；非发布者取消/确认返回 403；非当前接单跑腿员开始配送返回 403。
- `GET /api/order/hall` 的默认排序为 `create_time DESC, id DESC`；`sortBy=reward` 时按 `reward` 排序；`sortOrder` 仅接受 `asc` / `desc`。

### 4. 评价（已实现）

| 方法 | 路径 | 权限 | 说明 | 请求 | 主要返回数据 |
| --- | --- | --- | --- | --- | --- |
| POST | `/api/review`（也兼容 `/api/review/`） | 登录（订单发布方或当前接单跑腿员） | 提交评价：仅 `DONE` 状态可评；发布方自动记为 `USER_TO_RUNNER`，接单方自动记为 `RUNNER_TO_USER`；每方每单一次；被评人信用分增加 `score - 3`（最低 0）；双方均评价后订单变为 `REVIEWED` 并写入轨迹 | Body：`order_id`（或 `orderId`）、`score`（1–5）、`content`（选填，最多 500 字） | `ReviewVO` |
| GET | `/api/review/order/{id}` | 登录 | 查看某订单的双向评价（0–2 条） | Path：`id` | `List<ReviewVO>` |

说明：

- `ReviewVO` 字段：`id`、`orderId`、`reviewerId`、`reviewerNickname`、`revieweeId`、`revieweeNickname`、`score`、`content`、`roleType`、`createTime`。
- 非订单参与者提交评价返回 403；订单不是 `DONE` 状态返回 409；重复评价返回 409（唯一索引 `uk_review_order_reviewer (order_id, reviewer_id)` 兜底）。
- 被评价人由当前用户在订单中的身份自动确定，客户端不需要传 `revieweeId`；`role_type` 同样由服务端推导。
- 被评人信用分按 `(score - 3)` 增减：评分 5 加 2 分、评分 3 不变、评分 1 减 2 分，最低保持为 0；通过原子 SQL `GREATEST(0, credit_score + delta)` 更新。
- 当同一订单存在两条评价（发布方与接单方各一条）时，在同一事务中把订单状态由 `DONE` 改为 `REVIEWED`，并写入一条 `DONE → REVIEWED` 的“双方评价完成”轨迹。

### 5. 管理员-用户管理（AdminUserController，已实现）

基础路径 `/api/admin/user`，整个 Controller 使用 `@RequireRole({"ADMIN"})`。

| 方法 | 路径 | 权限 | 说明 | 请求 | 主要返回数据 |
| --- | --- | --- | --- | --- | --- |
| GET | `/api/admin/user/list` | 管理员 | 用户分页列表；`role` 精确筛选、`username` 关键字模糊筛选，按 `id` 倒序 | Query：`pageNum`、`pageSize`、`role`（可选：`USER` / `RUNNER` / `ADMIN`）、`username`（可选，用户名关键字） | `PageResult<UserVO>` |
| PUT | `/api/admin/user/{id}/status` | 管理员 | 启用或禁用用户；`status` 只接受 `1` 或 `0`；管理员不能禁用自己 | Path：`id`；Body：`{"status": 1}` | 更新后的 `UserVO` |
| PUT | `/api/admin/user/{id}/role` | 管理员 | 调整用户角色（`USER` / `RUNNER` / `ADMIN`），并同步认证状态；管理员不能修改自己的 `ADMIN` 角色 | Path：`id`；Body：`{"role": "RUNNER"}` | 更新后的 `UserVO` |

说明：

- 用户分页列表复用 `UserVO`，不返回 `password`；`username` 为 `LIKE '%关键字%'` 匹配；`role` 非法返回 400。
- 状态更新：`status` 非 0/1 返回 400；用户不存在返回 404；禁用当前登录管理员返回 400；被禁用用户登录返回 403，既有 token 调用需要账号状态校验的接口也返回 403。
- 角色更新：`role` 非法返回 400；设为 `RUNNER` 时 `cert_status` 同步为 2，设为 `USER` 或 `ADMIN` 时 `cert_status` 同步为 0；修改自己的角色为非 `ADMIN` 返回 400。
- 状态/角色更新前均通过 `SysUserMapper.selectByIdForUpdate` 加行锁，避免与认证审核并发修改认证状态。

### 6. 管理员-跑腿员审核（RunnerAuditController，已实现）

基础路径 `/api/admin/runner`，整个 Controller 使用 `@RequireRole({"ADMIN"})`。

| 方法 | 路径 | 权限 | 说明 | 请求 | 主要返回数据 |
| --- | --- | --- | --- | --- | --- |
| GET | `/api/admin/runner/pending` | 管理员 | 查询待审核跑腿员列表（`cert_status=1`），按 `update_time`、`id` 升序，不分页 | 无 | `List<UserVO>` |
| PUT | `/api/admin/runner/{id}/cert` | 管理员 | 审核认证：`pass=true` 通过（`role=RUNNER`、`cert_status=2`），`pass=false` 驳回（`role=USER`、`cert_status=3`） | Path：`id`；Body：`{"pass": true}` | 更新后的 `UserVO` |

说明：

- `pass` 为空返回 400；用户不存在返回 404；用户不是待审核状态返回 409“该用户不在待审核状态”。
- 审核通过后用户角色变为 `RUNNER`，但旧 token 中角色仍为 `USER`，需要重新登录后才能访问接单相关接口；驳回后用户可重新提交跑腿员申请（`cert_status` 变为 1）。

### 7. 管理员-订单总览（AdminOrderController，已实现）

基础路径 `/api/admin/order`，整个 Controller 使用 `@RequireRole({"ADMIN"})`。

| 方法 | 路径 | 权限 | 说明 | 请求 | 主要返回数据 |
| --- | --- | --- | --- | --- | --- |
| GET | `/api/admin/order/list` | 管理员 | 全平台订单分页列表，支持状态与创建时间范围筛选，按 `create_time`、`id` 倒序 | Query：`pageNum`、`pageSize`、`status`（可选）、`startTime`（可选）、`endTime`（可选） | `PageResult<OrderListVO>` |

说明：

- `startTime` / `endTime` 筛选的是订单的 `create_time`，支持 `yyyy-MM-dd HH:mm:ss`、ISO-8601 和 `yyyy-MM-dd` 三种格式；只传日期时，`startTime` 按当天 00:00:00、`endTime` 按当天 23:59:59 处理。
- 状态参数非法、时间格式非法、开始时间晚于结束时间均返回 400；分页上限 100。
- 列表返回订单摘要 `OrderListVO`，不包含联系方式、备注和轨迹；管理员如需详情可调用 `GET /api/order/{id}`（详情可见性校验允许管理员）。

### 8. 数据统计（StatsController，已实现）

基础路径 `/api/admin/stats`，整个 Controller 使用 `@RequireRole({"ADMIN"})`；聚合 SQL 集中在 `mapper/StatsMapper.xml`。

| 方法 | 路径 | 权限 | 说明 | 请求 | 主要返回数据 |
| --- | --- | --- | --- | --- | --- |
| GET | `/api/admin/stats/overview` | 管理员 | 汇总指标：总用户数、跑腿员数、今日订单、待接单数、完成率、平台交易额等 | 无 | `StatsOverviewVO` |
| GET | `/api/admin/stats/task-type-dist` | 管理员 | 任务类型订单占比（数量），适合饼图 | 无 | `List<TaskTypeDistVO>` |
| GET | `/api/admin/stats/daily-orders?days=7` | 管理员 | 最近 N 天（含今天）每日订单量，适合折线图 | Query：`days`（默认 7，范围 1–30） | `List<DailyOrderVO>` |
| GET | `/api/admin/stats/runner-rank?limit=10` | 管理员 | 跑腿员接单量排行，适合柱状图 | Query：`limit`（默认 10，范围 1–100） | `List<RunnerRankVO>` |

返回字段与统计口径：

- **`StatsOverviewVO`**：
  - `userCount`：全部 `sys_user` 账号数（包含管理员、普通用户和跑腿员）；
  - `runnerCount`：`role=RUNNER`、`cert_status=2`、`status=1` 的已认证且启用的跑腿员数；
  - `todayOrderCount`：创建时间在数据库当前日期内的订单数（不限状态）；
  - `pendingOrderCount`：状态为 `PENDING` 的订单数；
  - `totalOrderCount`：订单总数；
  - `completedOrderCount`：状态为 `DONE` 或 `REVIEWED` 的已完成订单数；
  - `completionRate`：`completedOrderCount / totalOrderCount`，保留 4 位小数（比例值，`0.6667` 表示 66.67%）；订单总数为 0 时为 `0.0000`；
  - `totalAmount`：状态为 `DONE` 或 `REVIEWED` 的订单 `reward` 合计，保留两位小数；没有已完成订单时为 `0.00`；未支付/待接单/取消订单不计入交易额。
- **`TaskTypeDistVO`**：`taskTypeId`、`taskTypeName`、`orderCount`；统计所有任务类型（以 `task_type` 左连接 `order_task`，没有订单的类型返回 0），按 `sort_order` 升序。
- **`DailyOrderVO`**：`date`（`yyyy-MM-dd`）、`orderCount`；范围为 `today - (days - 1)` 到 `today`（含今天），按日期升序，没有订单的日期补 0；非法 `days` 返回 400。
- **`RunnerRankVO`**：`runnerId`、`runnerNickname`、`orderCount`；按 `order_task.runner_id` 分组统计当前 `role=RUNNER` 的用户接单总量（包含该跑腿员接过的各状态订单），只返回有接单记录且当前仍为跑腿员的用户；按 `orderCount` 倒序、`runnerId` 升序，非法 `limit` 返回 400。

聚合 SQL 摘录（完整 SQL 见 `backend/src/main/resources/mapper/StatsMapper.xml`）：

```sql
-- 概览：用户/跑腿员子查询 + 今日、待接单、完成数与交易额
SELECT
    (SELECT COUNT(*) FROM sys_user) AS user_count,
    (SELECT COUNT(*) FROM sys_user
      WHERE role = 'RUNNER' AND cert_status = 2 AND status = 1) AS runner_count,
    (SELECT COUNT(*) FROM order_task
      WHERE create_time >= CURDATE()
        AND create_time < DATE_ADD(CURDATE(), INTERVAL 1 DAY)) AS today_order_count,
    (SELECT COUNT(*) FROM order_task WHERE status = 'PENDING') AS pending_order_count,
    (SELECT COUNT(*) FROM order_task) AS total_order_count,
    (SELECT COUNT(*) FROM order_task WHERE status IN ('DONE', 'REVIEWED')) AS completed_order_count,
    (SELECT COALESCE(SUM(reward), 0) FROM order_task
      WHERE status IN ('DONE', 'REVIEWED')) AS total_amount;

-- 任务类型占比
SELECT t.id AS task_type_id, t.name AS task_type_name, COUNT(o.id) AS order_count
FROM task_type t
LEFT JOIN order_task o ON o.task_type_id = t.id
GROUP BY t.id, t.name, t.sort_order
ORDER BY t.sort_order ASC, t.id ASC;

-- 每日订单量（Service 补齐没有订单的日期）
SELECT DATE(create_time) AS `date`, COUNT(*) AS order_count
FROM order_task
WHERE create_time >= #{startDate} AND create_time < #{endDateExclusive}
GROUP BY DATE(create_time)
ORDER BY DATE(create_time) ASC;

-- 跑腿员接单量排行
SELECT u.id AS runner_id, u.nickname AS runner_nickname, COUNT(o.id) AS order_count
FROM order_task o
INNER JOIN sys_user u ON u.id = o.runner_id
WHERE u.role = 'RUNNER'
GROUP BY u.id, u.nickname
ORDER BY order_count DESC, u.id ASC
LIMIT #{limit};
```

### 接口清单汇总

| 模块 | 实现状态 | 接口数量 | 公开接口 | 登录接口 | 管理员接口 |
| --- | --- | --- | --- | --- | --- |
| 认证与用户 | 已实现 | 5 | 2 | 3 | 0 |
| 任务类型 | 已实现 | 1 | 0 | 1 | 0 |
| 订单 | 已实现 | 9 | 0 | 9 | 0 |
| 评价 | 已实现 | 2 | 0 | 2 | 0 |
| 管理员-用户管理 | 已实现 | 3 | 0 | 0 | 3 |
| 管理员-跑腿员审核 | 已实现 | 2 | 0 | 0 | 2 |
| 管理员-订单总览 | 已实现 | 1 | 0 | 0 | 1 |
| 数据统计 | 已实现 | 4 | 0 | 0 | 4 |
| **合计** | — | **27** | **2** | **15** | **10** |

> 接口的统一响应断言、MockMvc 集成测试与 39 条真实 MySQL 功能/手工回归用例的结果见 [docs/TESTING.md](docs/TESTING.md)。

## 测试

- 完整后端测试：`cd backend && mvn test`（`mvn clean package` 会执行同一套测试），当前 **39 个测试通过**（28 个原有单元测试 + 11 个新增集成测试）。
- 新增集成测试位于 `backend/src/test/java/com/campus/runner/integration/`，使用 `test` profile、H2 的 MySQL 兼容模式与 `schema-test.sql`，不需要外部 MySQL；覆盖注册/登录/JWT 解析、401/403、发单 → 任务大厅 → 抢单、并发乐观锁抢单、非法状态流转、越权取消/确认、双向评价与信用分。
- 真实 MySQL 接口回归共执行 39 条功能/手工用例：36 条通过，3 条确认缺陷（降级管理员的旧 token 仍可访问管理端、后端缺少密码最小长度校验、非法参数类型返回 500）。完整用例表、实际结果以及 BUG-04 至 BUG-08 等潜在问题的修复建议见 [docs/TESTING.md](docs/TESTING.md)。
- 前端自动化测试尚未加入；前端验证以 `npm run build` 与开发服务器冒烟为主。

## 当前骨架范围与后续计划

已包含：

- 后端 Maven 工程、依赖配置、启动类与 `application.yml`（数据源、MyBatis、JWT 配置）；
- 通用基础设施：`Result`（`ok`/`fail`）、`ResultCode`、`PageResult`、`BizException`、`GlobalExceptionHandler`（含请求体解析失败 400、请求方法不支持 405）；
- 配置与权限组件：`CorsConfig`、`PasswordEncoderConfig`（`BCryptPasswordEncoder` Bean）、`WebMvcConfig`、`JacksonConfig`（LocalDateTime 序列化/反序列化）、`JwtUtil`、`JwtInterceptor`、`@RequireRole`、`OrderStatus`；
- 用户认证与权限模块：`UserController`、`UserService` / `UserServiceImpl`、注册/登录/资料修改 DTO、`UserVO` / `LoginVO`；用户名唯一校验、BCrypt 密码、JWT 登录拦截、`@RequireRole` 角色校验；
- 跑腿核心业务：
  - `TaskTypeController` / `TaskTypeService`：`GET /api/task-type/list`；
  - `OrderController` / `OrderService` / `OrderServiceImpl`：发布、我发布的、取消、确认完成、接单大厅（所有登录用户可浏览）、抢单（乐观锁，仅已认证跑腿员）、开始配送、我接的单、订单详情；
  - `OrderTrackService` / `OrderTrackServiceImpl`：统一封装 `recordTrack(orderId, from, to, desc)`，所有状态变更写入 `order_track`；
  - `ReviewController` / `ReviewService` / `ReviewServiceImpl`：双向评价、重复评价防护、信用分调整、双方评价后订单变为 `REVIEWED`；
- 管理员模块：
  - `AdminUserController` / `AdminUserService` / `AdminUserServiceImpl`：用户分页列表（role、username 关键字）、启用/禁用、调整角色（同步认证状态、防止自我禁用/自我降级）；
  - `RunnerAuditController` / `RunnerAuditService` / `RunnerAuditServiceImpl`：待审核列表、`pass` 通过/驳回（通过后 `role=RUNNER`、`cert_status=2`）；
  - `AdminOrderController` / `AdminOrderService` / `AdminOrderServiceImpl`：全平台订单总览（status、startTime/endTime、分页）；
  - `StatsController` / `StatsService` / `StatsServiceImpl` / `StatsMapper` / `StatsMapper.xml`：概览、任务类型分布、每日订单量、跑腿员排行及对应 COUNT / GROUP BY / DATE(create_time) 聚合 SQL；
  - 四个管理员 Controller 均使用类级 `@RequireRole({"ADMIN"})`；
  - 对应 DTO / VO：`OrderCreateRequest`、`CancelOrderRequest`、`ReviewCreateRequest`、`OrderListVO`、`OrderDetailVO`、`OrderTrackVO`、`ReviewVO`、`UserStatusRequest`、`UserRoleRequest`、`RunnerAuditRequest`、`StatsOverviewVO`、`TaskTypeDistVO`、`DailyOrderVO`、`RunnerRankVO`；
  - 订单、评价、管理员用户/审核写操作均使用 `@Transactional`，校验数据归属、角色与合法状态流转，并对关键更新加行锁；
- 5 个实体类、5 个实体 Mapper 接口 + `StatsMapper` 共 6 个 Mapper 接口与 6 个 XML：基础 CRUD、`SysUserMapper` 的查重/信用分/管理员查询/待审核查询/行锁、`TaskTypeMapper.selectEnabledList`、`OrderTaskMapper` 的大厅/我的订单/管理员总览/行锁/乐观锁方法、`OrderTrackMapper.selectByOrderId`、`ReviewMapper.selectByOrderId` / `selectByOrderAndReviewer`、`StatsMapper` 的四个聚合查询；
- 数据库初始化脚本 `sql/init.sql`：5 张表、主键、唯一键、外键、CHECK 约束、订单 `status` 与 `create_time` 索引，以及 3 个演示账号和 6 条任务类型数据；
- 前端业务页面（Vue 3 + Vite + Element Plus + Pinia + Vue Router + Axios + ECharts）：
  - Element Plus 按需引入（`unplugin-auto-import` + `unplugin-vue-components` + `ElementPlusResolver`）、图标全局注册、`el-config-provider` 中文 locale、`ElMessage`/`ElMessageBox` 样式；
  - `utils/request.js` Axios 实例（`baseURL=''`、10 秒超时、JWT 请求头、`code`/401/403 统一处理及错误提示）；`utils/dict.js` 状态、角色、认证状态字典；
  - `stores/user.js` Pinia 用户状态（`token` / `userInfo` / `role`）与 localStorage 持久化，`login` / `logout` / `getUserInfo` action；
  - API 模块：`api/user.js`、`api/taskType.js`、`api/order.js`、`api/review.js`、`api/admin.js`，覆盖用户、任务类型、订单、评价及管理端统计接口；
  - 用户端页面：`views/Hall.vue`（分类 Tab、排序、卡片、分页、抢单/申请提示）、`views/Publish.vue`（发单表单）、`views/OrderDetail.vue`（订单信息、轨迹时间线、按身份/角色/状态显示的取消/配送/确认/评价按钮、双向评价展示）、`views/MyOrders.vue`（我发布的/我接的单双 Tab、`el-table`、状态标签、筛选与分页）、`components/ReviewDialog.vue`（`el-rate` + 文字评价，提交刷新）；
  - 布局：用户端顶部导航 `layouts/Layout.vue`、管理端侧边菜单 `layouts/AdminLayout.vue`；
  - 管理端页面：`views/admin/Dashboard.vue`（指标卡 + ECharts 任务类型饼图、近 7 天订单折线图、跑腿员排行柱状图）、`views/admin/UserManage.vue`（用户搜索、启禁用、改角色）、`views/admin/RunnerAudit.vue`（审核通过/驳回）、`views/admin/OrderOverview.vue`（订单总览与筛选）；
  - 路由 `/login`、`/register`、`/hall`、`/publish`、`/order/:id`、`/my`、`/admin/dashboard`、`/admin/users`、`/admin/runner-audit`、`/admin/orders`，含未登录跳转和 `/admin/*` 的 `ADMIN` 角色校验；
  - Vite 开发服务器 `/api` → `http://localhost:8080` 代理（`changeOrigin: true`）；已执行 `npm run build` 验证生产构建通过；
- 后端测试（共 39 个用例）：28 个原有单元测试（Result、PageResult、BizException、GlobalExceptionHandler、OrderStatus、JwtUtil、JwtInterceptor、Mapper XML 解析）+ 11 个 MockMvc 集成测试（认证/权限、订单/并发、越权、双向评价），已通过 `mvn clean package` 验证；
- 测试文档 `docs/TESTING.md`：覆盖真实 MySQL 接口回归的 39 条功能/手工用例（36 条通过、3 条确认缺陷）、实际结果及 8 项潜在问题修复建议；
- 本 README 中的数据库设计说明、后端基础设施说明、`@RequireRole` 实现说明、订单/轨迹/评价核心实现、管理员与统计实现说明、统一响应规范、前端业务页面与接口调用、接口设计与实现清单及统计聚合 SQL。

尚未包含（后续迭代）：

- 个人信息编辑弹窗（`updateProfile` API 已提供，当前“个人信息”仅展示信息，编辑界面尚未接入）；
- 管理员取消订单、管理员维护任务类型/演示数据等扩展管理接口；
- 任务类型启用/禁用状态（当前表没有该字段）；
- 参数校验（Bean Validation）、服务端登出/刷新令牌、服务端实时角色校验（当前 JWT 角色在重新登录后生效）、订单通知/消息推送等增强能力；
- 前端自动化组件/端到端测试（当前以 `npm run build` 与开发服务器冒烟验证为主）；
- 生产部署配置（包括 JWT 密钥、数据源凭据的外部化配置）。

建议后续按“修复 BUG-01 至 BUG-04 等测试确认问题 → 个人信息编辑与前端自动化测试 → 管理员取消订单/任务类型维护等扩展 → 生产部署”的顺序推进。
