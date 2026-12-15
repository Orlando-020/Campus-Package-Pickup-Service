# 校园跑腿代取平台（campus-runner）

前后端分离的校园跑腿代取平台课程项目。后端使用 Spring Boot + MyBatis + MySQL，前端使用 Vue 3 + Vite + Element Plus。

> 当前已完成前后端工程骨架、数据库脚本、通用后端基础设施，以及**用户认证与权限模块**（JWT 签发与校验、登录拦截器、`@RequireRole` 角色校验、注册/登录/个人信息/跑腿员申请接口）；订单、评价、管理员审核、统计等业务模块将在后续迭代中实现。

## 技术栈

| 分层 | 技术 | 版本 |
| --- | --- | --- |
| 后端基础 | Spring Boot | 3.5.16 |
| 后端语言 | Java | 21 |
| 构建工具 | Maven | 3.9+ |
| 持久层 | MyBatis Spring Boot Starter | 3.0.5 |
| 数据库 | MySQL | 8.0.16+（使用 CHECK 约束） |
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
│       │   │   │   ├── PasswordEncoderConfig.java
│       │   │   │   ├── WebMvcConfig.java
│       │   │   │   └── package-info.java
│       │   │   ├── controller/
│       │   │   │   ├── UserController.java
│       │   │   │   └── package-info.java
│       │   │   ├── dto/
│       │   │   │   ├── LoginRequest.java
│       │   │   │   ├── ProfileUpdateRequest.java
│       │   │   │   ├── RegisterRequest.java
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
│       │   │   │   ├── SysUserMapper.java
│       │   │   │   ├── TaskTypeMapper.java
│       │   │   │   └── package-info.java
│       │   │   ├── service/
│       │   │   │   ├── impl/
│       │   │   │   │   ├── UserServiceImpl.java
│       │   │   │   │   └── package-info.java
│       │   │   │   ├── UserService.java
│       │   │   │   └── package-info.java
│       │   │   ├── util/
│       │   │   │   ├── JwtUtil.java
│       │   │   │   └── package-info.java
│       │   │   └── vo/
│       │   │       ├── LoginVO.java
│       │   │       ├── UserVO.java
│       │   │       └── package-info.java
│       │   └── resources/
│       │       ├── application.yml
│       │       └── mapper/
│       │           ├── OrderTaskMapper.xml
│       │           ├── OrderTrackMapper.xml
│       │           ├── ReviewMapper.xml
│       │           ├── SysUserMapper.xml
│       │           └── TaskTypeMapper.xml
│       └── test/
│           └── java/com/campus/runner/
│               ├── common/
│               │   ├── BizExceptionTest.java
│               │   ├── GlobalExceptionHandlerTest.java
│               │   ├── PageResultTest.java
│               │   └── ResultTest.java
│               ├── enums/
│               │   └── OrderStatusTest.java
│               ├── interceptor/
│               │   └── JwtInterceptorTest.java
│               ├── mapper/
│               │   └── MapperXmlTest.java
│               └── util/
│                   └── JwtUtilTest.java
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
│   └── init.sql
├── .gitignore
└── README.md
```

### 目录说明

| 路径 | 作用 |
| --- | --- |
| `backend/pom.xml` | Maven 工程配置：Spring Boot、Java 21、MyBatis、MySQL、Lombok、JJWT、BCrypt、commons-lang3 |
| `backend/src/main/java/com/campus/runner/CampusRunnerApplication.java` | Spring Boot 启动类，通过 `@MapperScan` 扫描 `com.campus.runner.mapper` |
| `backend/.../annotation/` | 自定义注解：`@RequireRole` 角色权限注解 |
| `backend/.../common/` | 通用组件：`Result<T>` 统一响应、`ResultCode` 响应码、`PageResult<T>` 分页结果、`BizException` 业务异常、`GlobalExceptionHandler` 全局异常处理 |
| `backend/.../config/` | Spring 配置：跨域 `CorsConfig`、JWT 拦截器注册 `WebMvcConfig`、BCrypt 密码编码器 `PasswordEncoderConfig` |
| `backend/.../controller/` | 控制层：当前包含用户认证接口 `UserController` |
| `backend/.../service/`、`service/impl/` | 业务层接口与实现：当前包含 `UserService` / `UserServiceImpl` |
| `backend/.../mapper/` | 5 个 MyBatis Mapper 接口（`@Mapper`），包含基础 CRUD、`count`、抢单乐观锁以及 `SysUserMapper.selectByUsername` |
| `backend/.../entity/` | 5 张表对应的实体类（`SysUser`、`TaskType`、`OrderTask`、`OrderTrack`、`Review`，Lombok `@Data`） |
| `backend/.../enums/` | 订单状态枚举 `OrderStatus` 及 `canTransfer(from, to)` 合法流转判断 |
| `backend/.../interceptor/` | `JwtInterceptor`：JWT 登录校验、request attribute 注入与 `@RequireRole` 角色校验 |
| `backend/.../util/` | `JwtUtil`：JWT 签发、解析、userId / role 提取 |
| `backend/.../dto/` | 请求参数对象：`RegisterRequest`、`LoginRequest`、`ProfileUpdateRequest` |
| `backend/.../vo/` | 返回给前端的视图对象：`UserVO`、`LoginVO`（不包含密码） |
| `backend/src/main/resources/application.yml` | 端口、数据源（默认 `campus_runner`，root/123456）、MyBatis、JWT（secret 与 expire=86400000）配置 |
| `backend/src/main/resources/mapper/` | 5 个 Mapper XML：基础 CRUD SQL、订单抢单乐观锁 SQL 及按用户名查询 SQL |
| `backend/src/test/` | 后端单元测试：统一响应、分页、业务异常、全局异常处理、订单状态流转、JWT 工具、登录拦截器与角色权限、Mapper XML 解析 |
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
| `sql/init.sql` | 数据库初始化脚本：创建 `campus_runner`、5 张业务表、索引、外键、CHECK 约束和预置数据 |
| `.gitignore` | 忽略 `backend/target/`、`frontend/node_modules/`、`frontend/dist/`、日志、IDE 目录、环境变量文件和本地缓存 |

`package-info.java` 用于说明各包职责；用户认证模块之外的业务代码仍会在后续迭代中补充。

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

后端启动后监听 `http://localhost:8080`。当前已注册 5 个 Mapper，但还没有业务 Controller；启动时 MyBatis 会解析 `resources/mapper` 下的 XML。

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
3. 后端接口路径统一以 `/api` 开头，返回统一响应结构（见“统一响应格式”）。
4. 当前后端已实现用户认证与权限模块（`/api/user/**`）以及统一响应、全局异常处理、跨域配置。调用受保护接口时需携带 `Authorization: Bearer <token>`：无 token、非法或过期 token 返回 401，角色不满足 `@RequireRole` 返回 403；任务类型、订单、评价、管理员、统计等接口仍待后续实现。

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
  用 `VARCHAR(20)` + CHECK 约束而不是 ENUM，与角色字段同理：可读性好、后续扩展状态时只需调整 CHECK。状态机由业务层通过 `OrderStatus.canTransfer` 控制：`PENDING → ACCEPTED → DELIVERING → DONE → REVIEWED`；取消分支为 `PENDING → CANCELLED`（发布者或管理员）和 `ACCEPTED → CANCELLED`（管理员），`DELIVERING` 及之后的状态不能取消。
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
- **`description VARCHAR(255)`**：给人看的轨迹描述，例如“发布订单”“跑腿员接单”“确认取件”“确认完成”“取消订单”，前端可直接按时间线展示。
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

后端已具备以下基础设施，业务层可以直接复用：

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
| 用户认证模块 | `controller/UserController.java`、`service/UserService.java`、`service/impl/UserServiceImpl.java` | 注册、登录、当前用户信息、跑腿员申请、个人资料修改；DTO/VO 见 `dto/`、`vo/` |
| 订单状态枚举 | `enums/OrderStatus.java` | 6 个状态与 `canTransfer(from, to)` 合法流转判断 |
| 实体类 | `entity/*.java` | `SysUser`、`TaskType`、`OrderTask`、`OrderTrack`、`Review`，均使用 Lombok `@Data` |
| Mapper 接口 | `mapper/*.java` | 5 个 `@Mapper` 接口，均含 `insert`、`selectById`、`updateById`、`selectList(offset, limit)`、`count`；`SysUserMapper` 额外提供 `selectByUsername` |
| Mapper XML | `resources/mapper/*.xml` | 与 5 个接口一一对应的基础 CRUD SQL；`SysUserMapper` 含按用户名查询 SQL，`OrderTaskMapper` 含抢单乐观锁 SQL |

### 实体、Mapper 与表对应关系

| 数据表 | 实体类 | Mapper 接口 | XML 文件 |
| --- | --- | --- | --- |
| `sys_user` | `SysUser` | `SysUserMapper` | `SysUserMapper.xml` |
| `task_type` | `TaskType` | `TaskTypeMapper` | `TaskTypeMapper.xml` |
| `order_task` | `OrderTask` | `OrderTaskMapper` | `OrderTaskMapper.xml` |
| `order_track` | `OrderTrack` | `OrderTrackMapper` | `OrderTrackMapper.xml` |
| `review` | `Review` | `ReviewMapper` | `ReviewMapper.xml` |

说明：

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

`OrderStatus.canTransfer(from, to)` 对上述规则返回 `true`，其余组合（包括参数为 `null`、`DELIVERING → CANCELLED`、`DONE → CANCELLED`）返回 `false`。因此管理员取消订单只能取消 `PENDING` 或 `ACCEPTED` 状态的订单。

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

## 系统接口设计清单

> 本节是系统接口设计与实现清单。**认证与用户模块（`/api/user/**`）已实现**：注册、登录、当前用户信息、修改资料、跑腿员认证申请；任务类型、订单、评价、管理员、统计模块目前仍为设计稿，将在后续迭代中实现。接口路径、角色、订单状态和字段命名均与 `sql/init.sql`、`OrderStatus` 枚举保持一致。

### 通用约定

- **Base URL**：`http://localhost:8080/api`
- **数据格式**：请求体和响应体均为 `application/json; charset=UTF-8`。
- **分页参数**：所有分页查询使用 `pageNum`（默认 1）和 `pageSize`（默认 10，最大 100）；返回 `data` 为 PageResult 结构，字段为 `total`、`list`、`pageNum`、`pageSize`。
- **鉴权方式**：公开接口只有 `/api/user/login`、`/api/user/register`；其余 `/api/**` 接口都需要登录，并在请求头携带 `Authorization: Bearer <token>`。`JwtInterceptor` 对缺失、非法或过期的 token 返回 401，`@RequireRole` 越权返回 403。
- **角色**：
  - `USER` 普通用户：可发布订单、确认完成、评价跑腿员，也可通过 `/api/user/runner/apply` 申请成为跑腿员；
  - `RUNNER` 跑腿员：已通过认证的跑腿员；可在注册时直接选择 `RUNNER`，也可由 `USER` 申请并经管理员审核后升级；可发布订单、浏览待接单订单、接单、确认取件、评价发布者；
  - `ADMIN` 管理员：管理用户、审核跑腿员认证、查看全部订单、取消 `PENDING` 或 `ACCEPTED` 状态的订单、查看统计数据，不参与发布、接单和评价；管理员只能由已有管理员维护，注册接口禁止创建。
- **认证状态**：`cert_status` 为 `0` 未认证、`1` 待审核、`2` 已通过、`3` 已驳回。注册为 `USER` 时默认为 `0`；注册为 `RUNNER` 时直接视为已认证（`2`）；`USER` 提交跑腿员申请后变为 `1`。只有 `role=RUNNER` 且 `cert_status=2` 且 `status=1` 的账号才能接单。
- **订单可见性**：`PENDING` 订单对发布者、已认证跑腿员和管理员可见；进入 `ACCEPTED` 及之后的状态，仅发布者、当前接单跑腿员和管理员可见。已登录用户可以查看用户收到的评价。
- **时间与金额**：时间格式统一为 `yyyy-MM-dd HH:mm:ss`（Asia/Shanghai）；赏金单位为元，最多两位小数。
- **权限列说明**：“登录”表示任意已登录用户；括号内为额外校验（角色、认证状态、订单归属等）；“管理员”表示需要 `ADMIN` 角色（后续接口会使用 `@RequireRole({"ADMIN"})`）。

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

状态流转（合法流转由 `OrderStatus.canTransfer(from, to)` 统一判断）：

- 发布订单：无 → `PENDING`，同时写入一条 `order_track`（`from_status=NULL`，`to_status=PENDING`）
- 接单：`PENDING → ACCEPTED`，`POST /api/orders/{id}/accept`
- 取件：`ACCEPTED → DELIVERING`，`POST /api/orders/{id}/pickup`
- 确认完成：`DELIVERING → DONE`，`POST /api/orders/{id}/confirm`
- 评价完成：当发布者和跑腿员都提交评价后，`DONE → REVIEWED`（由系统自动完成，同时写入轨迹）
- 发布者取消：`PENDING → CANCELLED`，`DELETE /api/orders/{id}`
- 管理员取消：`PENDING / ACCEPTED → CANCELLED`，`POST /api/admin/orders/{id}/cancel`

业务规则：

1. `USER` 和 `RUNNER` 都可以发布订单；只有已认证的跑腿员（`role=RUNNER`、`cert_status=2`、`status=1`）可以接单，且不能接自己发布的订单。
2. 接单使用乐观锁：服务端调用 `OrderTaskMapper.updateForGrab(id, runnerId, version)`，按 `version` 条件更新，`WHERE id=? AND status='PENDING' AND version=?`，同时写入 `runner_id`、把 `version+1`；只有一个并发请求能成功，其余返回 `409`。
3. 只有当前接单跑腿员可以执行“确认取件”，只有发布者可以执行“确认完成”。
4. 发布者只能在 `PENDING` 状态修改或取消订单；取消是逻辑取消（状态变为 `CANCELLED`），不物理删除订单，历史轨迹保留。
5. 订单为 `DONE` 时，发布者和接单跑腿员可以互相评价，每方对同一订单只能评价一次；双方均完成评价后订单变为 `REVIEWED`；只有一方评价时订单保持 `DONE`，另一方仍可继续评价。
6. 状态变更、写入 `order_track`、写入评价/更新为 `REVIEWED` 等涉及多表一致性的操作必须在同一事务中完成；不满足状态或权限时返回 `403` 或 `409`。
7. 管理员可以启用/禁用用户、审核跑腿员认证、查看全部订单、取消 `PENDING` 或 `ACCEPTED` 状态的订单；管理员不能禁用自己的账号；被禁用的用户不能登录和发起新操作，历史数据保留。
8. 待审核（`cert_status=1`）的用户不能再提交认证申请；被驳回（`cert_status=3`）的普通用户可以重新申请；审核通过后角色变为 `RUNNER`，`cert_status=2`。

### 1. 认证与用户（已实现）

| 方法 | 路径 | 权限 | 说明 | 请求 | 主要返回数据 |
| --- | --- | --- | --- | --- | --- |
| POST | `/api/user/register` | 公开 | 注册账号；`role` 仅允许 `USER` 或 `RUNNER`，缺省为 `USER`，传 `ADMIN` 返回 400；用户名重复返回 409 | Body：`username`、`password`、`nickname`、`phone`、`role` | 用户 `UserVO`（不返回密码） |
| POST | `/api/user/login` | 公开 | 校验用户名、BCrypt 密码与账号状态，签发 JWT；用户名/密码错误返回 401，账号禁用返回 403 | Body：`username`、`password` | `token`、`tokenType`（固定 `Bearer`）、`user`（`UserVO`） |
| GET | `/api/user/info` | 登录 | 查询当前登录用户信息（`userId` 来自拦截器写入的 request attribute） | 无 | 当前用户 `UserVO` |
| PUT | `/api/user/profile` | 登录 | 修改昵称、手机号、头像；只更新请求中非 `null` 的字段 | Body：`nickname`、`phone`、`avatar`（至少提供一项） | 更新后的用户 `UserVO` |
| POST | `/api/user/runner/apply` | 登录（`@RequireRole({"USER"})`） | 普通用户申请成为跑腿员：`cert_status` 由 0 或 3 置为 1（待审核）；审核中重复申请返回 409，非 `USER` 返回 403 | 无 | 更新后的用户 `UserVO` |

`UserVO` 字段：`id`、`username`、`nickname`、`phone`、`avatar`、`role`、`certStatus`、`creditScore`、`status`、`createTime`；任何接口都不返回 `password`。

说明：

- 注册为 `USER` 时 `cert_status=0`；注册为 `RUNNER` 时直接视为已认证（`cert_status=2`）。`USER` 提交跑腿员申请后角色保持 `USER`、`cert_status=1`，管理员审核通过后升级为 `RUNNER`、`cert_status=2`（管理员审核接口属于管理员模块，当前为设计稿）。
- 注册接口的 `role` 缺省为 `USER`；传 `ADMIN` 或其他值统一返回 400（`role 仅允许 USER 或 RUNNER，禁止注册 ADMIN`）。
- 密码只保存 BCrypt 密文；`PUT /api/user/profile` 的 DTO 不包含 `role`、`status`、`password`，不能被用于提权。
- JWT 为无状态令牌，退出登录由前端清除本地令牌；当前不提供服务端登出/刷新接口。

### 2. 任务类型（设计稿）

| 方法 | 路径 | 权限 | 说明 | 请求 | 主要返回数据 |
| --- | --- | --- | --- | --- | --- |
| GET | `/api/task-types` | 登录 | 查询任务类型列表，按 `sort_order` 升序 | 无 | 数组：`id`、`name`、`icon`、`sortOrder` |

### 3. 跑腿订单（设计稿）

| 方法 | 路径 | 权限 | 说明 | 请求 | 主要返回数据 |
| --- | --- | --- | --- | --- | --- |
| GET | `/api/orders` | 登录（已认证跑腿员） | 接单大厅分页列表，仅返回 `PENDING` 订单，按 `create_time` 倒序 | Query：`pageNum`、`pageSize`、`taskTypeId`、`keyword` | 分页订单摘要 |
| POST | `/api/orders` | 登录（`USER` / `RUNNER`） | 发布跑腿订单，生成 `order_no` 并写入初始轨迹 | Body：订单字段（见下表） | 新订单 `id`、`orderNo` |
| GET | `/api/orders/{id}` | 登录（按订单可见性校验） | 查看订单详情 | Path：`id` | 订单详情 |
| PUT | `/api/orders/{id}` | 登录（发布者，`PENDING`） | 修改订单内容 | Path：`id`；Body：订单字段（见下表） | 更新后的订单详情 |
| DELETE | `/api/orders/{id}` | 登录（发布者，`PENDING`） | 取消订单：`PENDING → CANCELLED`，写入轨迹，保留历史记录 | Path：`id` | `null` |
| POST | `/api/orders/{id}/accept` | 登录（已认证跑腿员，非发布者，`PENDING`） | 接单：`PENDING → ACCEPTED`，乐观锁更新 `runner_id`、`version`，写入轨迹 | Path：`id` | 更新后的订单摘要 |
| POST | `/api/orders/{id}/pickup` | 登录（当前接单跑腿员，`ACCEPTED`） | 确认取件：`ACCEPTED → DELIVERING`，写入轨迹 | Path：`id` | 更新后的订单摘要 |
| POST | `/api/orders/{id}/confirm` | 登录（发布者，`DELIVERING`） | 确认完成：`DELIVERING → DONE`，写入轨迹 | Path：`id` | 更新后的订单摘要 |
| GET | `/api/orders/mine/published` | 登录（`USER` / `RUNNER`） | 我发布的订单分页列表 | Query：`pageNum`、`pageSize`、`status` | 分页订单摘要 |
| GET | `/api/orders/mine/accepted` | 登录（已认证跑腿员） | 我接单的订单分页列表 | Query：`pageNum`、`pageSize`、`status` | 分页订单摘要 |
| GET | `/api/orders/{id}/tracks` | 登录（按订单可见性校验） | 查询订单轨迹时间线，按 `create_time` 升序 | Path：`id` | 数组：轨迹记录 |

发布/修改订单的请求体字段（对应 `order_task` 表字段）：

| 字段 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| `taskTypeId` | number | 是 | 任务类型 ID，必须存在于 `task_type` 表 |
| `reward` | number | 是 | 赏金，必须大于 0，最多两位小数，单位元 |
| `pickupAddr` | string | 是 | 取件/购买/办理地点，最多 255 字符 |
| `deliveryAddr` | string | 是 | 送达地点，最多 255 字符 |
| `expectTime` | string | 是 | 期望完成时间，格式 `yyyy-MM-dd HH:mm:ss`，必须晚于当前时间 |
| `remark` | string | 否 | 备注信息，最多 500 字符 |
| `contact` | string | 是 | 联系方式，最多 50 字符 |

返回数据说明：

- **订单摘要**：`id`、`orderNo`、`taskTypeId`、`taskTypeName`、`publisherId`、`publisherNickname`、`runnerId`、`runnerNickname`、`reward`、`pickupAddr`、`deliveryAddr`、`expectTime`、`status`、`version`、`createTime`、`updateTime`。
- **订单详情**：订单摘要的全部字段，再加上 `remark`、`contact`；不返回用户密码等敏感字段。
- **轨迹记录**：`id`、`fromStatus`、`toStatus`、`operatorId`、`operatorName`、`description`、`createTime`。
- **关键词搜索**：`keyword` 对 `pickup_addr`、`delivery_addr`、`remark` 做模糊匹配。
- 接单的乐观锁由服务端使用数据库中的 `version` 完成，客户端调用接单接口时不需要传 `version`；订单摘要和详情会返回 `version`，便于前端展示与后续扩展。

### 4. 评价（设计稿）

| 方法 | 路径 | 权限 | 说明 | 请求 | 主要返回数据 |
| --- | --- | --- | --- | --- | --- |
| POST | `/api/orders/{id}/reviews` | 登录（订单参与者，订单为 `DONE`，本人尚未评价） | 评价订单对方，每方每单一次；双方均评价后订单变为 `REVIEWED` | Path：`id`；Body：`score`、`content` | 评价记录：`id`、`orderId`、`reviewerId`、`revieweeId`、`score`、`content`、`roleType`、`createTime` |
| GET | `/api/orders/{id}/reviews` | 登录 | 查询某订单的全部评价（0–2 条） | Path：`id` | 评价记录数组（含评价人、被评价人昵称） |
| GET | `/api/users/{id}/reviews` | 登录 | 查询某位用户收到的评价 | Path：`id`；Query：`pageNum`、`pageSize` | 分页评价列表（含评价人昵称、评分、内容、方向、时间） |

说明：

- 被评价人由当前用户在订单中的身份自动确定（发布者评接单跑腿员、跑腿员评发布者），客户端不需要传 `revieweeId`；`role_type` 也由服务端推导。
- `score` 为 1–5 的整数，必填；`content` 选填，最多 500 字。
- 订单为 `DONE` 时，发布者和跑腿员分别可以提交一次评价；当同一订单下的两条评价（两个不同评价人）都存在时，服务端在同一事务中把订单状态改为 `REVIEWED`，并写入一条 `DONE → REVIEWED` 的系统轨迹。
- 评价提交后不支持修改或删除；同一评价人对同一订单重复提交由唯一索引 `uk_review_order_reviewer` 和业务校验共同拦截，返回 `409`。

### 5. 管理员（设计稿）

| 方法 | 路径 | 权限 | 说明 | 请求 | 主要返回数据 |
| --- | --- | --- | --- | --- | --- |
| GET | `/api/admin/users` | 管理员 | 用户分页列表 | Query：`pageNum`、`pageSize`、`keyword`、`role`、`status`、`certStatus` | 分页用户摘要（不含密码） |
| PATCH | `/api/admin/users/{id}/status` | 管理员 | 启用或禁用用户，不能禁用自己 | Path：`id`；Body：`status`（`1` 正常 / `0` 禁用） | 更新后的用户状态 |
| PATCH | `/api/admin/users/{id}/cert-status` | 管理员 | 审核跑腿员认证（仅 `cert_status=1` 的用户可审核） | Path：`id`；Body：`certStatus`（`2` 通过 / `3` 驳回） | 更新后的用户摘要 |
| GET | `/api/admin/orders` | 管理员 | 全部订单分页列表 | Query：`pageNum`、`pageSize`、`status`、`taskTypeId`、`keyword` | 分页订单摘要 |
| POST | `/api/admin/orders/{id}/cancel` | 管理员 | 取消订单（仅 `PENDING` / `ACCEPTED` 可取消，状态变为 `CANCELLED`） | Path：`id` | 更新后的订单摘要 |

说明：审核通过时把 `role` 设为 `RUNNER`、`cert_status` 设为 `2`；驳回时 `cert_status` 设为 `3`，角色保持 `USER`。管理员取消订单、审核认证时同样需要保持数据一致性（必要时写入轨迹/更新状态）。

### 6. 数据统计（设计稿，ECharts 图表数据）

| 方法 | 路径 | 权限 | 说明 | 请求 | 主要返回数据 |
| --- | --- | --- | --- | --- | --- |
| GET | `/api/statistics/overview` | 管理员 | 平台概览指标 | 无 | `userCount`、`runnerCount`、`orderCount`、`statusCounts`、`completionRate` |
| GET | `/api/statistics/orders/trend` | 管理员 | 最近 N 天订单趋势，用于折线图 | Query：`days`（默认 7，范围 1–30） | 数组：`{ date, publishedCount, completedCount }` |
| GET | `/api/statistics/task-types` | 管理员 | 各任务类型的订单数量，用于饼图 | 无 | 数组：`{ taskTypeId, taskTypeName, count }` |

字段说明：

- `statusCounts`：按订单状态计数的对象，键为 6 个订单状态值；没有订单的状态也要返回数量 0。
- `runnerCount`：已认证且未禁用的跑腿员数量（`role=RUNNER`、`cert_status=2`、`status=1`）。
- `completionRate`：完成订单数占全部订单数的比例，`(DONE + REVIEWED) / orderCount`，订单数为 0 时返回 0。
- 趋势数据的 `date` 格式为 `yyyy-MM-dd`；`publishedCount` 为当日新发布订单数，`completedCount` 为当日完成订单数。

### 接口清单汇总

| 模块 | 接口数量 | 公开接口 | 登录接口 | 管理员接口 |
| --- | --- | --- | --- | --- |
| 认证与用户（已实现） | 5 | 2 | 3 | 0 |
| 任务类型 | 1 | 0 | 1 | 0 |
| 跑腿订单 | 11 | 0 | 11 | 0 |
| 评价 | 3 | 0 | 3 | 0 |
| 管理员 | 5 | 0 | 0 | 5 |
| 数据统计 | 3 | 0 | 0 | 3 |
| **合计** | **28** | **2** | **18** | **8** |

## 当前骨架范围与后续计划

已包含：

- 后端 Maven 工程、依赖配置、启动类与 `application.yml`（数据源、MyBatis、JWT 配置）；
- 通用基础设施：`Result`（`ok`/`fail`）、`ResultCode`、`PageResult`、`BizException`、`GlobalExceptionHandler`（含请求体解析失败 400、请求方法不支持 405）；
- 配置与权限组件：`CorsConfig`、`PasswordEncoderConfig`（`BCryptPasswordEncoder` Bean）、`WebMvcConfig`、`JwtUtil`、`JwtInterceptor`、`@RequireRole`、`OrderStatus`；
- 用户认证与权限模块：`UserController`（`/api/user/register`、`/api/user/login`、`/api/user/info`、`/api/user/profile`、`/api/user/runner/apply`）、`UserService` / `UserServiceImpl`、注册/登录/资料修改 DTO、`UserVO` / `LoginVO`；密码 BCrypt 加密、注册用户名唯一校验、登录校验账号状态、JWT 登录拦截、`@RequireRole` 角色校验；
- 5 个实体类、5 个 Mapper 接口与 5 个 XML：基础 `insert`、`selectById`、`updateById`、`selectList(offset, limit)`、`count`，`SysUserMapper.selectByUsername`，以及 `OrderTaskMapper.updateForGrab` 抢单乐观锁；
- 数据库初始化脚本 `sql/init.sql`：5 张表、主键、唯一键、外键、CHECK 约束、订单 `status` 与 `create_time` 索引，以及 3 个演示账号和 6 条任务类型数据；
- 前端 Vite + Vue 3 工程、Element Plus / Pinia / Vue Router / Axios / ECharts 依赖、Pinia/Router/Element Plus 入口接入、Axios 实例与 `/api` 代理；
- 后端单元测试（Result、PageResult、BizException、GlobalExceptionHandler、OrderStatus、JwtUtil、JwtInterceptor、Mapper XML 解析，共 28 个用例）；
- 本 README 中的数据库设计说明、后端基础设施说明、`@RequireRole` 实现说明、统一响应规范和系统接口设计与实现清单。

尚未包含（后续迭代）：

- 管理员接口：用户启用/禁用、跑腿员认证审核、全部订单与统计等；`@RequireRole({"ADMIN"})` 目前只由拦截器单测验证，尚未挂到实际管理员接口；
- 任务类型、订单、评价、统计对应的 Controller / Service 与完整业务流程（订单状态流转、轨迹写入、抢单、双向评价等）；
- 参数校验（Bean Validation）、动态查询条件封装、修改密码、登出/刷新令牌、服务端实时角色校验等增强能力；
- 业务接口的自动化集成测试与更完整的测试用例；
- 前端业务页面、Pinia 业务 store、API 模块、ECharts 图表页面；
- 生产部署配置。

建议后续按“管理员审核与用户管理 → 任务类型 → 订单发布/抢单/状态流转 → 评价 → 统计 → 前端页面联调”的顺序推进。
