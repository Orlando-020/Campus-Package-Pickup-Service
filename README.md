# 校园跑腿代取平台 Campus Runner
未提供平台，这只是一份作业，不用细看，还有很多问题
> 一个面向校园场景的互助跑腿平台：普通用户发布代取快递、代买、代送文件等任务，已认证跑腿员在任务大厅抢单并配送，发布方与跑腿员双方确认送达后完成，发布方对跑腿员评价并形成信誉约束；信誉分低于 60 的跑腿员停止接单，管理员负责用户、认证审核、订单总览与数据统计。

## 一、项目简介

校园里经常出现“快递点离宿舍太远、课程太满没时间取件、临时需要代买或代送文件”等情况，而愿意顺路帮忙的同学缺少统一的信息发布与任务结算渠道。本项目将零散的校园跑腿需求集中到一个平台中，提供**发单、抢单、配送、确认、评价**的完整闭环：

- **发单**：用户选择任务类型（取快递、代买、代送文件、打印、排队、其他），填写取件地址、送达地址、赏金、期望完成时间、联系方式和备注，并可上传快递单照片作为取件凭证；
- **抢单**：已认证跑腿员在任务大厅按类型筛选、按赏金或发布时间排序，使用乐观锁抢单，保证同一订单只会被一个人抢到；接单后任务摘要仍保留在任务大厅展示并更新为对应状态，双方确认完成后订单退出大厅、不再占用大厅资源；
- **配送**：接单跑腿员开始配送并可上传送达照片，发布方可实时查看订单时间线、凭证照片和状态；
- **完成**：配送完成后接单跑腿员确认送达、发布方确认收货；跑腿员先确认时仍待发布方确认，发布方先确认收货则系统默认送达完成并自动补记跑腿员确认时间，无需接单跑腿员再次确认，订单进入 `DONE`（已完成待评价）；
- **评价**：仅发布方对跑腿员评价，跑腿员不能给发布方打分；发布方可选择匿名评价（展示为“匿名用户”且隐藏评价人 ID/昵称）；评价提交后订单进入 `REVIEWED` 终态；
- **信誉分**：默认 100 分、最高 100 分、最低 0 分；好评加分、差评扣分，用户取消和超时自动取消按规则扣分；跑腿员信誉分低于 60 分暂停接单，任务大厅展示发布者当前信誉分。
- **账号安全**：注册时用户名全局唯一，密码允许重复但会进行强度评估；安全性过低时提示尽快修改，建议使用大小写字母、数字和特殊字符组合（长度至少 8 位）。注册与注销账户均需通过图像滑动验证码；“我的”页面提供修改密码和注销账户入口。注销会从数据库物理删除账户及其订单、轨迹、评价、联系消息，不保留个人数据。
- **接单方准入**：普通人申请成为跑腿员、直接注册 RUNNER 都必须在注册/申请时提供联系电话（或资料中已有电话）；管理员待审核列表可查看联系电话，可通过 `pass=true` 通过或 `pass=false` 驳回，驳回后申请人可补充资料并重新申请；
- **联系管理员**：发布方、接单方都可以就自己参与的订单（或一般咨询）给管理员留言，管理员在后台查看并回复，留言人可查看自己的留言与回复记录；
- **管理员改状态**：管理员可在订单总览强制更改任意有效订单状态，不受普通用户状态机限制；系统记录管理员调整轨迹、增加版本号，并自动补齐 `DONE`/`REVIEWED` 缺失的双方确认时间。
- **超时自动取消**：Spring `@Scheduled` 定时任务扫描超过期望完成时间 + X 仍停留在 `PENDING`/`ACCEPTED` 的订单，自动置为 `CANCELLED` 并追加系统轨迹。

平台采用**三角色 RBAC**：

| 角色 | 定位 | 核心能力 |
| --- | --- | --- |
| `USER` 普通用户 | 发单方 | 发布订单、取消自己的待接单订单、确认收货、评价接单跑腿员、申请成为跑腿员（必须提供电话）、联系管理员、修改密码与注销账户 |
| `RUNNER` 跑腿员 | 接单方 | 已认证且信誉分不低于 60 时浏览大厅、抢单、开始配送、确认送达、查看我接的单、联系管理员、修改密码与注销账户；不能评价发布方 |
| `ADMIN` 管理员 | 平台运营方 | 用户管理、跑腿员认证审核（可通过/驳回）、全平台订单总览与改状态、查看并回复联系消息、数据统计看板；可修改密码，不支持自助注销 |

项目还提供 JWT 无状态认证、BCrypt 密码加密、密码强度评估、图像滑动验证码、账户注销、图片上传与预览、订单轨迹时间线、统一响应格式 `Result{code,message,data}`、全局异常处理、Knife4j + springdoc OpenAPI 交互式接口文档、ECharts 管理端看板、基于 H2 的 MockMvc 自动化测试，以及 Docker Compose 一键部署方案。测试说明与验收记录见 [docs/TESTING.md](docs/TESTING.md)。

## 二、技术栈

| 层次 | 技术 | 版本 / 说明 |
| --- | --- | --- |
| 后端语言 | Java | 21 |
| 后端框架 | Spring Boot | 3.5.16 |
| 持久层 | MyBatis Spring Boot Starter | 3.0.5，XML 映射 SQL |
| 数据库 | MySQL | 8（建议 8.0.16+，项目使用 CHECK 约束） |
| JWT | JJWT（api / impl / jackson） | 0.12.7 |
| 密码加密 | spring-security-crypto（BCrypt） | 由 Spring Boot BOM 管理；不引入完整 Spring Security |
| 图像滑动验证码 | JDK 21 内置 AWT / ImageIO | 服务端生成 PNG 背景图与拼图块，不依赖外部验证码服务 |
| 辅助库 | Lombok、commons-lang3 | 由 Spring Boot BOM 管理 |
| 后端测试 | JUnit 5、Spring Boot Test、MockMvc、H2 | H2 为 test 作用域，使用 MySQL 兼容模式 |
| 前端框架 | Vue | 3.5.47 |
| 前端构建 | Vite | 8.4.3 |
| UI 组件库 | Element Plus + @element-plus/icons-vue | 2.14.9 / 2.3.2，按需自动引入 |
| 状态管理 | Pinia | 4.1.0 |
| 前端路由 | Vue Router | 5.7.1 |
| HTTP 客户端 | Axios | 1.22.0 |
| 数据可视化 | ECharts | 6.1.0 |
| 按需引入工具 | unplugin-auto-import / unplugin-vue-components | 21.1.0 / 32.1.0 |
| 接口文档 | Knife4j + springdoc-openapi | Knife4j 5.0.0（`/doc.html`）、springdoc 2.10.2（OpenAPI 3.1、Swagger UI、JWT Bearer） |
| 部署 | Docker Compose、Nginx | 多阶段镜像；Nginx 托管前端并代理 `/api`、`/uploads` 和接口文档 |

后端默认监听 `8080` 端口，前端 Vite 开发服务器监听 `5173` 端口，并通过 `/api` 代理访问后端。前端使用 Element Plus 按需引入和图标全局注册，管理端使用 ECharts 按模块引入。

后端启动后可访问交互式接口文档：Knife4j `http://localhost:8080/doc.html`、Swagger UI `http://localhost:8080/swagger-ui.html`、OpenAPI JSON `http://localhost:8080/v3/api-docs`。

## 三、系统架构图

系统采用前后端分离架构：前端是 Vue 3 单页应用，所有业务请求以 JSON 形式发送到后端；后端通过 JWT 拦截器完成登录校验和角色校验，再由 Controller、Service、Mapper 分层完成业务处理。

```text
┌──────────────────── 浏览器端：Vue 3 SPA（http://localhost:5173）────────────────────┐
│ 页面：登录/注册、任务大厅、发单、订单详情、我的订单、管理后台                     │
│ 状态：Pinia（token / userInfo / role）  路由：Vue Router（登录与 ADMIN 路由守卫）  │
│ 请求：Axios（自动携带 Authorization: Bearer <JWT>）                               │
│ UI：Element Plus   图表：ECharts   开发代理：Vite /api、/uploads → localhost:8080    │
└───────────────────────────────────────┬─────────────────────────────────────────────┘
                                        │ HTTP + JSON
                                        ▼
┌──────────────────── Spring Boot 3.5.16 后端（http://localhost:8080）───────────────┐
│  JWT 鉴权：JwtInterceptor 校验签名与有效期 → 注入 userId、role                        │
│  RBAC：读取 @RequireRole（方法优先于类）→ 无权限返回 401/403 统一 Result             │
│        │                                                                             │
│        ▼                                                                             │
│  Controller  /api/user、/api/task-type、/api/upload、/api/order、/api/review、/api/admin/** │
│        │                                                                             │
│        ▼                                                                             │
│  Service  RBAC 业务兜底 + 归属/参与方校验 + OrderStatus 状态机 + 事务                │
│           抢单：updateForGrab 乐观锁；取消/配送/确认/评价：行锁保护                  │
│        │                                                                             │
│        ▼                                                                             │
│  MyBatis Mapper + XML：动态条件 SQL、条件 UPDATE、FOR UPDATE、统计聚合               │
│  统一响应：Result{code, message, data}；GlobalExceptionHandler 统一异常处理          │
└───────────────────────────────────────┬─────────────────────────────────────────────┘
                                        │ JDBC
                                        ▼
┌──────────────────────── MySQL 8 数据库 campus_runner ──────────────────────────────┐
│  sys_user   task_type   order_task   order_track   review                          │
└────────────────────────────────────────────────────────────────────────────────────┘
```

一次受到保护的请求大致经过以下链路：

1. 用户登录成功后，后端返回 JWT，前端保存到 Pinia 与 localStorage；
2. Axios 在请求头中注入 `Authorization: Bearer <token>`；
3. `JwtInterceptor` 解析并校验 token，将 `userId`、`role` 写入 request attribute；
4. 拦截器读取 Controller 方法或类上的 `@RequireRole`，角色不匹配时返回 HTTP 403；
5. Service 再次执行账号状态、跑腿员认证状态、订单归属、订单参与方、当前状态等业务校验；
6. `OrderServiceImpl` 负责状态机流转，`OrderTaskMapper.updateForGrab` 负责抢单乐观锁；状态变更与 `order_track` 轨迹写入处于同一事务；
7. 所有接口返回统一的 `Result` 结构：`code` 为业务码，`message` 为提示信息，`data` 为业务数据。

> 开发环境下由 Vite 将 `/api` 与 `/uploads` 代理到后端；上传接口把文件保存到本地 `upload` 目录，并通过 `/uploads/**` 提供静态访问。生产环境可将前端 `dist/` 交给 Nginx 等静态服务器，并通过反向代理将 `/api` 转发到后端、将 `/uploads` 映射到上传目录。

## 四、核心设计亮点

### 1. 订单状态机

订单状态定义在 `OrderStatus` 枚举中，普通用户的业务状态流转必须先通过 `OrderStatus.canTransfer(from, to)` 检查；管理员可通过专用接口强制调整订单状态（走管理员轨迹，不受普通状态机限制，见“核心设计亮点 → 管理员更改订单状态”）。

```text
主流程：

  PENDING（待接单）
     │  跑腿员抢单（乐观锁，已认证且启用）
     ▼
  ACCEPTED（已接单）
     │  接单跑腿员开始配送
     ▼
  DELIVERING（配送中）
     │  跑腿员确认送达后等待发布方确认收货；或发布方先确认收货则默认送达完成
     ▼
  DONE（已完成待评价）
     │  发布方评价跑腿员
     ▼
  REVIEWED（已评价，终态）

取消分支（人工取消）：

  PENDING（待接单）  ── 发布方取消（取消说明可选） ──►  CANCELLED（已取消，终态）
  ACCEPTED（已接单） ── 发布方取消（必须填写取消说明） ──► CANCELLED（已取消，终态）

取消分支（系统自动取消）：

  PENDING（待接单）/ ACCEPTED（已接单） ── 超过 expect_time + X 仍未流转 ──► CANCELLED（已取消，终态）
```

状态与动作对应关系如下：

| 当前状态 | 触发动作 | 目标状态 | 操作角色 / 接口 | 关键约束 |
| --- | --- | --- | --- | --- |
| `PENDING` 待接单 | 抢单 | `ACCEPTED` 已接单 | 已认证且信誉分不低于 60 的跑腿员，`PUT /api/order/{id}/grab` | 不能抢自己发布的订单；乐观锁条件更新成功才流转；信誉分低于 60 返回 403 |
| `PENDING` 待接单 | 取消 | `CANCELLED` 已取消 | 发布方，`PUT /api/order/{id}/cancel` | 发布方可直接取消，取消说明可选 |
| `ACCEPTED` 已接单 | 开始配送 | `DELIVERING` 配送中 | 当前接单跑腿员，`PUT /api/order/{id}/deliver` | 只有接单的跑腿员可以开始配送 |
| `ACCEPTED` 已接单 | 取消 | `CANCELLED` 已取消 | 发布方，`PUT /api/order/{id}/cancel` | 必须填写 `reason` 取消说明 |
| `DELIVERING` 配送中 | 双方确认送达 | `DONE` 已完成待评价 | 发布方确认收货、接单跑腿员确认送达，均调用 `PUT /api/order/{id}/confirm` | 跑腿员先确认送达时保持 `DELIVERING`，待发布方确认收货后流转；**发布方先确认收货时系统默认送达完成并自动补记跑腿员确认时间，无需跑腿员再次确认，直接流转 DONE**；确认时间记录在 `publisher_confirm_time`、`runner_confirm_time` |
| `DONE` 已完成待评价 | 发布方评价跑腿员 | `REVIEWED` 已评价 | 仅订单发布方，`POST /api/review` | 跑腿员不能评价发布方；发布方每单只能评价一次，提交后立即由 `DONE` 变为 `REVIEWED` |
| `PENDING` 待接单或 `ACCEPTED` 已接单 | 超时自动取消 | `CANCELLED` 已取消 | 系统定时任务（无 HTTP 接口） | 当前时间超过 `expect_time + X`；系统写轨迹，`operator_id` 为空 |
| 任意状态 | 管理员更改订单状态 | 指定任意有效状态 | 管理员，`PUT /api/admin/order/{id}/status` | 不受普通状态机限制；增加版本号并写管理员轨迹；目标为 `DONE`/`REVIEWED` 时补齐缺失的双方确认时间 |
| 其他组合 | — | — | — | `canTransfer` 返回 false，业务层抛出 409 冲突 |

设计说明：

- 对普通用户而言，`PENDING` 和 `ACCEPTED` 是仅有的两个可取消状态；`DELIVERING` 开始后不再允许直接取消，`REVIEWED` 和 `CANCELLED` 是普通流转下的终态。管理员可通过专用接口执行强制状态调整，该入口不改变普通用户的状态机约束；
- `DONE` 与 `REVIEWED` 分开，是为了表达“配送已由双方确认完成、发布方尚未评价”与“发布方评价完成、交易闭环结束”这两个业务阶段；
- 任务大厅只展示进行中的订单：`PENDING`、`ACCEPTED`、`DELIVERING`（接单后任务摘要仍保留展示）；双方确认完成变为 `DONE` 后订单立即退出任务大厅，`REVIEWED`、`CANCELLED` 也不展示，但完成后订单仍保留在双方的“我的订单”中用于查看历史与发布方评价。只有 `PENDING` 可抢单；只有 `DONE` 订单允许发布方提交评价；信誉分低于 60 的跑腿员不能抢单，恰好 60 分仍可抢单；状态与操作不符时统一返回 HTTP 409 和明确提示；
- 抢单使用乐观锁条件更新；取消、开始配送、确认送达、提交评价、管理员改状态等需要多重校验的操作使用 `SELECT ... FOR UPDATE` 行锁，并在事务内重新读取订单状态，防止并发状态变更产生脏写；
- 除发布方手动取消外，后台定时任务会对超过期望完成时间 + X 仍为 `PENDING`/`ACCEPTED` 的订单执行系统自动取消；自动取消同样通过状态机校验并写入轨迹，其 `operator_id` 为空；
- 每次合法状态变更都会追加一条 `order_track` 记录，状态和轨迹不可分割；管理员强制调整也通过专门的 `recordAdminTrack` 写入管理员轨迹，`operator_id` 为管理员用户 ID。

### 2. 抢单乐观锁防超卖

这里所说的“超卖”是**同一个订单被多个跑腿员同时抢到**。如果把抢单实现成“先查状态、再更新状态”的两条语句，两个并发请求可能同时读到 `PENDING`，随后都执行更新，导致一单多接。

项目在 `order_task` 表中增加 `version` 字段，抢单使用单条带版本条件的 UPDATE 完成：

```sql
-- OrderTaskMapper.xml：updateForGrab
UPDATE order_task
SET runner_id = #{runnerId},
    status = 'ACCEPTED',
    version = version + 1
WHERE id = #{id}
  AND status = 'PENDING'
  AND version = #{version}
```

Service 中根据受影响行数判断抢单结果：

```java
// OrderServiceImpl.grab，方法使用 @Transactional(isolation = Isolation.READ_COMMITTED)
// 先校验 requireCertifiedRunner(userId) 与 creditScoreService.canAcceptOrders(跑腿员信誉分)，
// 信誉分低于 60 时直接返回 403，不会执行下面的条件更新
int updated = orderTaskMapper.updateForGrab(orderId, userId, order.getVersion());
if (updated == 0) {
    // 订单已被别人抢走，或状态/版本已变化
    throw new BizException(ResultCode.CONFLICT, "手慢了已被抢");
}

// 只有更新成功才写入轨迹，状态更新与轨迹写入同一事务
orderTrackService.recordTrack(orderId, OrderStatus.PENDING, OrderStatus.ACCEPTED, "抢单成功");
```

原理说明：

1. 两个跑腿员几乎同时发出抢单请求，都先读到订单 `status=PENDING`、`version=0`；
2. 两个请求随后各自执行同一条 `WHERE id=? AND status='PENDING' AND version=0` 的条件 UPDATE；
3. 数据库对同一行的写操作具有原子性和行级互斥，先执行成功的请求把 `status` 改为 `ACCEPTED`、`version` 改为 `1`；
4. 后执行的请求重新判断 WHERE 条件时，`status` 已不是 `PENDING`，且 `version` 已不等于 `0`，条件不成立，受影响行数为 `0`；
5. Service 看到 `updated == 0` 后抛出 409 业务异常“手慢了已被抢”，事务回滚，不会插入抢单成功轨迹；
6. 最终数据库中只有一位跑腿员成为 `runner_id`，`version` 只增加一次，轨迹表中只有一条 `PENDING → ACCEPTED` 记录。

**为什么这样能解决并发问题？**

- 把“判断 + 修改”合并到数据库的一条 UPDATE 中，利用数据库对同一行的原子写操作，消除 Java 层“先查再改”的时间窗口；
- `status='PENDING'` 保证业务状态正确，`version=#{version}` 提供标准的 CAS（Compare-And-Swap）乐观锁条件。即使未来出现其他并发更新路径，版本不一致也会让旧的抢单请求失败；
- 不需要提前对订单加悲观锁，只在真正执行 UPDATE 时占用数据库行锁，避免把查找、权限校验等步骤都包进锁；
- 抢单失败方直接返回 409，不写轨迹；抢单成功方在同一事务中更新订单和插入轨迹，保证数据一致。

**与行锁的分工**：取消、双方确认送达、提交评价等操作涉及“读取状态 → 校验归属/参与方 → 修改状态 → 写轨迹”多步逻辑，Service 使用 `selectByIdForUpdate` 加行锁并重新校验；抢单的主要竞争点可以压缩成一条条件更新，因此采用乐观锁，兼顾正确性和吞吐量。

**验证方式**：MockMvc 集成测试使用 `CountDownLatch` 同时发出两个跑腿员的抢单请求，验证只有一个请求成功，另一个返回 409；真实 MySQL 回归也验证了 `HTTP 200 / 409`、订单 `version=1` 且只有一条 `ACCEPTED` 轨迹。

### 3. 多角色 RBAC

系统使用 `USER`、`RUNNER`、`ADMIN` 三种角色，权限控制分为三层：

1. **认证**：除公开的注册、登录和 `GET /api/captcha/slider` 外，`/api/**` 接口都必须携带有效 JWT；
2. **角色校验**：Controller 方法或类上的 `@RequireRole` 由 `JwtInterceptor` 统一校验；
3. **业务校验**：Service 层继续检查账号状态、跑腿员认证状态、订单归属、订单参与方等更细粒度的条件。
4. **账号实时状态**：`AccountStatusInterceptor` 每次请求读取数据库，已注销账号的旧 JWT 返回 401，被禁用账号返回 403，响应仍为统一 `Result`。

权限矩阵（不含“公开接口”）：

| 能力 | USER | RUNNER | ADMIN |
| --- | --- | --- | --- |
| 查询任务类型、浏览任务大厅 | ✓ | ✓ | ✓ |
| 发布订单、查看我发布的订单 | ✓ | ✓ | — |
| 取消自己的 PENDING / ACCEPTED 订单 | ✓ | ✓ | — |
| 确认自己订单的送达/收货（发布方确认收货、接单跑腿员确认送达） | ✓ | ✓（仅当前接单跑腿员时） | — |
| 抢单、开始配送、查看我接的单 | — | ✓（需 `cert_status=2`、账号启用，抢单还要求信誉分 ≥ 60） | — |
| 查看订单详情与轨迹 | 仅订单参与方 | 仅订单参与方 | ✓ |
| 评价接单跑腿员（仅发布方，跑腿员不能评价发布方） | ✓（仅订单发布方） | ✓（仅订单发布方） | — |
| 联系管理员（可关联自己参与的订单，并查看自己的留言及回复） | ✓ | ✓ | — |
| 修改自己的登录密码 | ✓ | ✓ | ✓ |
| 注销自己的账户（管理员不支持自助注销） | ✓ | ✓ | — |
| 申请成为跑腿员（必须提供联系电话） | ✓ | — | — |
| 用户管理、角色调整、启禁用 | — | — | ✓ |
| 跑腿员认证审核（通过 / 驳回申请） | — | — | ✓ |
| 全平台订单总览、统计看板 | — | — | ✓ |
| 管理员更改订单状态 | — | — | ✓ |
| 查看并回复联系管理员消息 | — | — | ✓ |

角色校验注解示例：

```java
@RestController
@RequestMapping("/api/admin/user")
@RequireRole({"ADMIN"})              // 类级权限：该 Controller 下全部接口要求 ADMIN
public class AdminUserController {
    // ...
}

@PutMapping("/{id}/grab")
@RequireRole({"RUNNER"})             // 方法级权限：抢单要求 RUNNER
public Result<OrderDetailVO> grab(@PathVariable("id") Long id,
                                  @RequestAttribute(JwtInterceptor.ATTR_USER_ID) Long userId) {
    return Result.ok(orderService.grab(userId, id));
}
```

`JwtInterceptor` 先校验 token 的签名与有效期，取出 JWT 中的 `userId` 和 `role`，再按以下顺序解析权限：

```text
请求进入
  → 无 token / token 非法 / token 过期 → 401 + Result.fail
  → token 有效：request.setAttribute("userId", ...)、request.setAttribute("role", ...)
  → 查找 HandlerMethod
  → 先取方法上的 @RequireRole，没有则取类上的 @RequireRole
  → 当前 role 不在允许列表中 → 403 + Result.fail
  → 进入 Controller → Service 业务校验 → Mapper/数据库
```

补充说明：

- **认证状态**：`sys_user.cert_status` 取值为 `0` 未认证、`1` 待审核、`2` 已通过、`3` 已驳回。抢单、开始配送、我接的单除了要求角色为 `RUNNER`，Service 还要求 `cert_status=2` 且账号 `status=1`；抢单还要求 `credit_score >= 60`，低于 60 返回 403“信誉分低于 60，已暂停接单”；开始配送和进行中订单的处理不受该门槛影响；
- **归属校验**：取消只能由发布方操作；确认送达/收货必须由订单发布方（确认收货）或当前接单跑腿员（确认送达）操作；评价只能由发布方发起；跑腿员开始配送必须满足“当前用户是接单跑腿员”，不能仅凭角色越权；
- **管理员接口**：`AdminUserController`、`RunnerAuditController`、`AdminOrderController`、`AdminContactController`、`StatsController` 均在类级别标注 `@RequireRole({"ADMIN"})`；管理员不能禁用自己，也不能将自己的角色降级为非 ADMIN；
- **前端守卫**：Vue Router 根据 Pinia 中的 token 与 role 做页面级跳转控制，`/admin/**` 页面使用独立侧边栏 `AdminLayout`；但后端才是权限的最终判断方，前端守卫不替代后端校验；
- **认证流程**：公开注册接口拒绝 `ADMIN`，支持 `USER` / `RUNNER`（缺省 `USER`）。注册 `RUNNER` 必须填写电话，当前实现中直接以 `RUNNER` 注册会自动视为已认证（`cert_status=2`）；`USER` 可通过“申请跑腿员（必须提供电话）→ 管理员审核（`pass=true` 通过 / `pass=false` 驳回）”的流程获得资格。管理员调整用户角色为 `RUNNER`、审核通过申请时也都会再次检查联系电话，缺少电话返回 400；
- **联系管理员**：`ContactController` 在类级别标注 `@RequireRole({"USER","RUNNER"})`，发布方或接单跑腿员可提交留言并关联自己参与的订单（非参与方返回 403）；管理员通过 `AdminContactController` 查看并回复，普通用户不能访问管理端；
- **JWT 角色刷新**：当前 JWT 是无状态令牌，角色变更后需要重新登录才能获得新的角色声明；账号注销或禁用已由 `AccountStatusInterceptor` 每请求查询数据库即时拦截（旧 token 分别返回 401/403）。更进一步的角色即时刷新可引入 `token_version` 或在拦截器中使用数据库最新角色。

### 4. 订单轨迹时间线

`order_track` 表记录订单的每一次关键状态变更，是订单详情页时间线和纠纷追溯的数据来源。核心字段包括：

- `order_id`：所属订单；
- `from_status`、`to_status`：变更前后的订单状态；
- `operator_id`：本次操作人；
- `description`：展示给用户的轨迹说明；
- `create_time`：记录时间。

订单轨迹由 `OrderTrackServiceImpl.recordTrack(orderId, fromStatus, toStatus, description)` 统一写入，业务 Service 在状态修改的同一个事务中调用，确保不会出现“订单状态已变但轨迹缺失”或“轨迹写了但状态更新失败”的不一致。

| 业务动作 | 状态变化 | 轨迹说明示例 |
| --- | --- | --- |
| 发布订单 | `null → PENDING` | `创建` |
| 抢单成功 | `PENDING → ACCEPTED` | `抢单成功` |
| 开始配送 | `ACCEPTED → DELIVERING` | `开始配送` |
| 双方确认送达（发布方确认收货 + 跑腿员确认送达） | `DELIVERING → DONE` | `双方确认完成` |
| 取消待接单订单 | `PENDING → CANCELLED` | `取消订单`，可附带说明 |
| 取消已接单订单 | `ACCEPTED → CANCELLED` | `取消订单（已接单）：<取消说明>` |
| 发布方评价跑腿员 | `DONE → REVIEWED` | `发布方评价完成` |

前端 `views/OrderDetail.vue` 使用 Element Plus 的 `el-timeline` 渲染轨迹列表，同时结合订单状态和当前用户身份显示“取消订单、开始配送、确认收货/确认送达、去评价”等按钮。单方确认只更新订单详情中的双方确认时间字段，不产生状态轨迹；双方都确认后统一写入一条 `DELIVERING → DONE` 轨迹。轨迹只追加、不提供修改或删除接口，前端也无法伪造轨迹。

### 5. 单向信誉评价与 credit_score

当订单状态为 `DONE`（双方均已确认送达/收货）时，仅由订单发布方对接单跑腿员进行评价，跑腿员不能给发布方打分：

- 评价人必须是订单发布方，被评人是该订单的接单跑腿员；跑腿员或其他用户调用 `POST /api/review` 返回 403“仅发布方可以评价接单跑腿员”；
- 评分 `score` 为 1～5 分，`content` 为文字评价，可为空（服务端做长度校验）；
- 请求可选 `anonymous`（默认 `false`）：发布方可以选择匿名评价。为 `true` 时数据库仍保存真实 `reviewer_id` 以保证每单一次的唯一约束与审计，但接口返回和评价列表会隐藏评价人身份：`reviewerId=null`、`reviewerNickname=匿名用户`、`anonymous=true`；前端显示“匿名评价”标签，不展示发布方昵称；
- 评价类型固定为 `USER_TO_RUNNER`（发布方评价跑腿员），不再接受 `RUNNER_TO_USER`；
- 同一订单、同一评价人只能评价一次：Service 先检查是否已评价，`review` 表再通过唯一索引 `uk_review_order_reviewer (order_id, reviewer_id)` 兜底，重复请求返回 409；
- 仅 `DONE` 状态可以评价；提交成功后，跑腿员信誉分立即按规则变化，订单由 `DONE` 变为 `REVIEWED`，并写入 `发布方评价完成` 轨迹；不再存在等待第二份评价的中间状态。

信誉分变化规则：

```text
信誉分变化量 = 当前评分 - 3
```

因此 5 分对应 `+2`，4 分对应 `+1`，3 分对应 `0`，2 分对应 `-1`，1 分对应 `-2`。信誉分更新使用原子 SQL，并以 `LEAST(100, GREATEST(0, ...))` 将结果限制在 0～100：

```sql
-- SysUserMapper.xml：addCreditScore
UPDATE sys_user
SET credit_score = LEAST(100, GREATEST(0, credit_score + #{delta})),
    update_time = CURRENT_TIMESTAMP
WHERE id = #{id}
```

`credit_score` 默认值为 100、最高 100、最低 0；仅被评价跑腿员加分/扣分，发布方信誉分不因评价变化（只受取消/超时扣分影响）。评价与信誉分计算均与订单状态更新处于同一事务：

```text
发布方提交评价
  → 参数校验 + 仅发布方可评价 + 订单必须为 DONE
  → 锁定订单行（SELECT ... FOR UPDATE）
  → 插入 review（USER_TO_RUNNER，记录 anonymous 匿名标记，唯一键防重复）
  → 更新被评跑腿员 credit_score（score - 3，最终截断到 0～100）
  → DONE → REVIEWED，写入“发布方评价完成”轨迹
```

正常流程示例：跑腿员当前信誉分为 98，发布方给出 5 星评价后信誉分变为 100（达到上限 100，不会变成 100 以上）；发布方信誉分保持 100 不变；订单最终状态为 `REVIEWED`。若发布方给出 1 星评价，跑腿员信誉分按 `score - 3` 扣 2 分。

信誉分同时用于接单资格：信誉分低于 60 的跑腿员不能抢单；取消、超时场景的扣分规则以及任务大厅信誉分展示见“8. 信誉分规则与任务大厅展示”。

### 6. 图片上传与凭证照片

订单支持上传快递单/取件凭证照片和送达照片，图片必须通过独立的 multipart 接口上传，订单接口只保存图片 URL。这样做既避免在订单接口中混入文件流的复杂处理，也便于前端先上传、预览，再提交订单。

**接口**：`POST /api/upload/image`，请求格式为 `multipart/form-data`，字段名为 `file`，需要登录（不限制具体角色）。文件保存到配置项 `app.upload.dir` 指定的目录（默认相对后端工作目录的 `upload/`），文件名使用 UUID 重命名，格式为 `/uploads/<uuid>.<ext>`，并返回：

- `url`：相对地址，例如 `/uploads/2f3c...e1.png`，前端提交订单时保存该值；
- `fullUrl`：当前域名的完整地址，方便直接访问；
- `fileName`、`originalName`、`size`、`contentType`：服务端文件名、原始文件名、字节数和 MIME 类型。

上传校验与安全措施：

- 仅允许 JPG、PNG、GIF、WebP，单张最大 5MB（`spring.servlet.multipart` 配置与服务层双重校验）；
- 通过文件头魔数识别真实图片格式，而不是信任原始扩展名；非图片文件返回 400；
- 使用 UUID 重命名并校验目标路径仍在 `upload` 目录下，避免路径穿越和文件名冲突；
- 上传接口返回统一 `Result`；未登录、缺少 `file` 字段、文件过大、格式错误或保存失败都返回对应的统一响应。

**静态访问**：`WebMvcConfig` 将 `/uploads/**` 映射到本地上传目录，因此返回的 URL 可以直接在浏览器中以 `http://localhost:8080/uploads/...` 访问。前端开发环境需要通过 Vite 的 `/uploads` 代理访问该地址；生产环境由 Nginx 等反向代理把 `/uploads` 转发到后端或静态目录。

**订单凭证字段**：

- 发单请求 `POST /api/order` 可携带 `waybill_photo`（快递单照片 URL，选填）；
- 开始配送请求 `PUT /api/order/{id}/deliver` 的请求体可选，可携带 `delivery_photo`（送达照片 URL，选填）；
- 两个字段分别保存到 `order_task.waybill_photo`、`order_task.delivery_photo`，并在 `OrderDetailVO` 中返回 `waybillPhoto`、`deliveryPhoto`；
- 已有旧数据库可通过 `sql/migration_20261215_order_photos.sql` 增加这两个字段，全新安装直接执行 `sql/init.sql` 即可。

**前端实现**：`components/PhotoUpload.vue` 封装 Element Plus `el-upload`（`list-type="picture-card"`），提供：

- 客户端图片类型与 5MB 大小预校验；
- 通过 Axios（`api/upload.js`）上传到 `/api/upload/image`，自动携带 JWT；
- 上传成功后即时显示缩略图，点击缩略图打开 `el-dialog` 大图预览；
- 删除图片后同步清空表单字段；
- 发单页用于上传快递单照片，订单详情页的“开始配送”弹窗用于上传送达照片；订单详情使用 `el-image` 展示并支持点击预览凭证照片。

`curl` 示例：

```bash
curl -X POST http://localhost:8080/api/upload/image \
  -H "Authorization: Bearer <token>" \
  -F "file=@slip.png"
```

响应示例：

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "url": "/uploads/2f3c1e0a8d5b4a7f9c6e8b1d2f3a4c5e.png",
    "fullUrl": "http://localhost:8080/uploads/2f3c1e0a8d5b4a7f9c6e8b1d2f3a4c5e.png",
    "fileName": "2f3c1e0a8d5b4a7f9c6e8b1d2f3a4c5e.png",
    "originalName": "slip.png",
    "size": 67,
    "contentType": "image/png"
  }
}
```

### 7. 超时订单自动取消

为避免订单长期停留在 `PENDING` 或 `ACCEPTED` 占用平台资源，系统使用 Spring `@Scheduled` 定时任务扫描超时订单，自动取消并写入系统轨迹。

**触发条件**：订单状态为 `PENDING` 或 `ACCEPTED`，且 `expect_time + X < now`（等价于 `expect_time < now - X`）。X 由 `app.order.auto-cancel.grace-minutes` 配置，默认 30 分钟。

**调度配置**：

```yaml
app:
  order:
    auto-cancel:
      enabled: true            # 关闭后不启用调度（test profile 置为 false）
      grace-minutes: 30        # X：期望完成时间后的宽限期，单位分钟
      fixed-delay-ms: 60000    # 上次执行完成后等待 60 秒再扫描
      initial-delay-ms: 30000  # 应用启动后 30 秒首次执行
```

**调度入口**：

```java
@Scheduled(fixedDelayString = "${app.order.auto-cancel.fixed-delay-ms:60000}",
        initialDelayString = "${app.order.auto-cancel.initial-delay-ms:30000}")
public void cancelTimeoutOrders() {
    int cancelled = orderTimeoutService.cancelExpiredOrders();
    if (cancelled > 0) {
        log.info("超时订单自动取消完成，本次取消 {} 单", cancelled);
    }
}
```

**扫描与取消流程**：

1. `OrderTaskMapper.selectTimeoutOrderIds(deadline, 200)` 查询候选订单，按 `expect_time`、`id` 升序，单次最多 200 单；
2. 对每个候选订单调用 `selectByIdForUpdate` 加行锁，重新检查当前状态是否仍为 `PENDING`/`ACCEPTED`、`expect_time` 是否仍早于截止时间；
3. 使用 `OrderStatus.canTransfer(from, CANCELLED)` 校验状态流转合法性；
4. 将订单状态更新为 `CANCELLED`，并调用 `OrderTrackService.recordTrack(...)` 写入系统自动取消轨迹；
5. 定时任务没有 HTTP 请求上下文，`operator_id` 为 `NULL`，前端时间线显示为“系统”。

候选订单查询 SQL：

```sql
SELECT id
FROM order_task
WHERE status IN ('PENDING', 'ACCEPTED')
  AND expect_time < #{deadline}
ORDER BY expect_time ASC, id ASC
LIMIT #{limit}
```

自动取消轨迹示例：

- `PENDING`：`超过期望完成时间 30 分钟仍未接单，系统自动取消`
- `ACCEPTED`：`超过期望完成时间 30 分钟仍未开始配送，系统自动取消`

实现说明：

- `OrderTimeoutCancelJob` 中的 `@Scheduled` 方法只负责调度、异常隔离和日志；实际业务在 `OrderTimeoutServiceImpl.cancelExpiredOrders()` 中，方法使用 `@Transactional(isolation = READ_COMMITTED)`，订单状态更新与轨迹写入处于同一事务；
- `SchedulingConfig` 通过 `app.order.auto-cancel.enabled` 控制是否注册 `@EnableScheduling`；测试 profile 中该值为 `false`，测试直接调用 `OrderTimeoutService`，避免定时任务干扰测试数据；真实运行时默认开启；
- 行锁与二次校验避免与抢单、开始配送等并发操作冲突；单次处理上限为 200 单，剩余订单在下一轮调度继续处理；
- 超时自动取消同时执行信誉分扣减：发布方 -2 分；若订单为 `ACCEPTED`，接单跑腿员另 -5 分（完整规则见下一节）；
- 已取消、配送中、已完成、已评价等非候选状态不会因该任务改变；
- 自动取消属于后台行为，不新增 HTTP 接口。答辩演示时可将 `initial-delay-ms`、`fixed-delay-ms` 临时调小，或使用较短的 `grace-minutes` 观察执行效果。

**验证方式**：`OrderTimeoutIntegrationTest` 覆盖 `PENDING`/`ACCEPTED` 到期自动取消、写入系统轨迹、`operator_id` 为空、宽限期内不取消、`DELIVERING` 不取消以及重复扫描幂等；此外在真实 MySQL 上以短调度间隔验证了 `@Scheduled` 自动执行。

### 8. 信誉分规则、接单门槛与任务大厅展示

信誉分保存在 `sys_user.credit_score`，默认 100、最高 100、最低 0。所有变化由 `CreditScoreService` 统一处理，并与对应订单操作处于同一事务。

| 场景 | 变化对象 | 信誉分变化 |
| --- | --- | --- |
| 发布方评价 5 星（好评） | 被评价跑腿员 | +2 |
| 发布方评价 4 星（好评） | 被评价跑腿员 | +1 |
| 发布方评价 3 星（中评） | 被评价跑腿员 | 0 |
| 发布方评价 2 星（差评） | 被评价跑腿员 | -1 |
| 发布方评价 1 星（差评） | 被评价跑腿员 | -2 |
| 发布方取消 PENDING 订单 | 发布方 | -1 |
| 发布方取消 ACCEPTED 订单 | 发布方 | -2 |
| 超时自动取消 PENDING 订单 | 发布方 | -2 |
| 超时自动取消 ACCEPTED 订单 | 发布方、接单跑腿员 | 发布方 -2，接单跑腿员 -5 |

设计说明：

- 评价规则沿用 `score - 3`，通过 `CreditScoreService.applyReviewCredit` 统一执行；评价只会调整被评价跑腿员的信誉分。跑腿员不能给发布方打分，发布方信誉分只受取消/超时扣分影响；
- 发布方手动取消订单时由 `OrderServiceImpl.cancel` 调用 `CreditScoreService.applyCancelPenalty`；超时自动取消时由 `OrderTimeoutServiceImpl.cancelExpiredOrders` 调用 `CreditScoreService.applyTimeoutPenalty`；
- 信誉分更新使用 `SysUserMapper.xml` 中的原子 SQL `LEAST(100, GREATEST(0, credit_score + #{delta}))`，避免并发覆盖，并把结果限制在 0～100：100 分后继续获得好评仍保持 100，0 分后继续扣分仍为 0；全新安装的 `sys_user` 表也用 CHECK 约束同步限制 0～100；
- 信誉分扣减与订单状态更新、轨迹写入处于同一事务，任一步失败都会整体回滚；重复扫描已取消订单不会重复扣分；
- **接单门槛**：`OrderServiceImpl.grab` 在已认证、启用校验之后调用 `CreditScoreService.canAcceptOrders`；跑腿员信誉分低于 60 时返回 HTTP 403“信誉分低于 60，已暂停接单”，不执行抢单更新、不写轨迹；恰好 60 分仍可抢单。该门槛只限制新接单，已有订单仍可继续开始配送、确认送达，查看我接的单也不受影响；
- 用户当前信誉分可通过 `GET /api/user/info` 的 `creditScore` 字段查看，管理员用户列表也包含 `creditScore`。

**任务大厅展示**：

- 任务大厅只返回进行中订单（`PENDING`、`ACCEPTED`、`DELIVERING`）：接单后任务信息继续保留展示，双方确认完成进入 `DONE` 后订单自动退出大厅（`REVIEWED`、`CANCELLED` 同样不展示），但完成后仍可在“我的订单”中查看与评价；响应仍排除当前用户自己发布的订单；前端只有 `PENDING` 状态显示“抢单”按钮，当前接单跑腿员可点击“查看我的接单”；
- `OrderListVO` 新增 `publisherCreditScore` 字段，由 `OrderServiceImpl.fillOrderListFields` 在组装订单摘要时从发布者用户记录回填；
- 任务大厅、我的订单、管理员订单总览以及订单详情都会返回该字段（无需新增 HTTP 接口）；
- 前端 `Hall.vue` 在任务卡片的发布者信息旁展示“发布者信誉分”，并按分数显示颜色：90 分及以上绿色、60～89 分橙色、60 分以下红色；
- 当前登录用户是信誉分低于 60 的跑腿员时，`Hall.vue` 会显示红色警告条并禁用抢单按钮；即使绕过前端直接请求抢单接口，后端仍会以 403 拒绝；
- 信誉分作为公开信息，帮助跑腿员在抢单前评估发布者；大厅仍不返回联系方式、备注等敏感字段。

**验证**：`CreditScoreIntegrationTest` 验证手动取消按状态扣分、大厅返回 `publisherCreditScore`、超时自动取消对发布方和接单跑腿员扣分，以及信誉分 59 不能抢单、60 分可抢单；`ReviewIntegrationTest` 验证仅发布方能评价跑腿员、评价后 `DONE` → `REVIEWED`、5 星 +2 受 100 分上限约束（100→100、98→100）、跑腿员尝试评价发布方返回 403。历史轮次的真实 MySQL 验证确认了取消/超时扣分和大厅展示同步更新：取消 ACCEPTED 后发布方 100→98、取消 PENDING 后 98→97；两个超时订单自动取消后发布方 97→93、接单跑腿员 100→95。

### 9. OpenAPI 交互式接口文档（Knife4j + springdoc）

后端已集成 `knife4j-openapi3-jakarta-spring-boot-starter 5.0.0` 与 `springdoc-openapi-starter-webmvc-ui 2.10.2`，生成 OpenAPI 3.1 文档并提供两套可交互的文档界面：

| 入口 | 地址 | 说明 |
| --- | --- | --- |
| Knife4j | `http://localhost:8080/doc.html` | 中文界面的交互式文档，支持分组、搜索、Authorize 和在线调试 |
| Swagger UI | `http://localhost:8080/swagger-ui.html` | springdoc 提供的 Swagger UI，自动跳转到 `/swagger-ui/index.html` |
| OpenAPI JSON | `http://localhost:8080/v3/api-docs` | 可供代码生成器、Postman、Apifox 等工具导入的 OpenAPI 3.1 JSON |
| Swagger 配置 | `http://localhost:8080/v3/api-docs/swagger-config` | 供 Knife4j 与 Swagger UI 读取文档配置 |

文档建设内容：

- 全部 36 个业务接口均添加了 `@Tag`、`@Operation`（含唯一 `operationId`、`summary` 和 `description`）以及必要的 `@Parameter` / `@Schema` 注解；
- 请求 DTO、响应 VO、`TaskType` 以及统一响应模型 `Result<T>`、`PageResult<T>` 均补充了字段级 `@Schema` 描述、示例和取值范围；
- 路径参数、查询参数、分页参数、状态筛选和图片上传 `multipart/form-data` 的 `file` 二进制字段均有清晰的 OpenAPI 定义；
- 控制器中由 JWT 拦截器注入的 `@RequestAttribute`（userId、role 等）通过 `@Parameter(hidden = true)` 隐藏，不会出现在接口参数列表中；
- 除公开的注册、登录和 `GET /api/captcha/slider` 外，其余接口都标注 `@SecurityRequirement(name = "BearerAuth")`；`OpenApiConfig` 注册 HTTP Bearer（JWT）安全方案，Knife4j / Swagger UI 中可点击 **Authorize** 填入登录返回的 token 后直接调试；
- `springdoc.paths-to-match: /api/**` 只收集业务接口。发布订单与提交评价接口同时兼容末尾带 `/` 的路径，`OpenApiConfig` 中的 `OpenApiCustomizer` 在文档里移除了重复的兼容路径，因此文档仍准确展示 36 个接口；
- 统一响应的 OpenAPI schema 包含 `code`（响应状态码）、`message`（相关信息）和 `data`（业务数据）三个字段；
- 文档端点位于 `/api/**` 之外，默认无需 JWT 即可打开；生产环境如不希望公开文档，可在 Nginx 或网关层限制访问；
- Docker Compose 部署时，Nginx 会将 `/doc.html`、`/swagger-ui.html`、`/swagger-ui/**`、`/webjars/**`、`/v3/api-docs/**` 转发到后端，因此默认 `http://localhost:8080/doc.html` 同样可用。

**验证**：`OpenApiIntegrationTest` 解析 `/v3/api-docs`，断言 36 个接口的 `operationId` 集合、每个接口的 summary/description/tag、JWT 安全标注、统一响应 `code/message/data` schema、上传接口的二进制 `file` 字段以及 `BearerAuth` 安全方案；同时验证 `/doc.html`、`/swagger-ui/index.html` 和 `/v3/api-docs/swagger-config` 在未登录时可访问。

### 10. 账号安全：密码强度、滑动验证与注销账户

**注册密码策略**

- 用户名必须全局唯一：Service 先按用户名查询，数据库 `uk_sys_user_username` 唯一索引再做并发兜底，重复注册返回 409“用户名已存在”；
- 密码不做跨账号唯一性校验，可以与其他账号相同，也可复用旧密码；不会因为“密码重复”拒绝注册；
- `PasswordSecurityVO.evaluate` 的强密码标准为：长度至少 8 位，且同时包含大写字母、小写字母、数字和特殊字符。不满足时 `weak=true`，`Result.message` 与 `data.passwordSecurity.message` 会提示“密码安全性过低，需更改密码；建议使用大小写字母、数字和特殊字符组合，长度至少 8 位”，并在 `passwordSecurity.suggestions` 中列出缺少的项；
- 弱密码**不强制阻断**注册（仍返回 HTTP 200），但注册页会实时显示强度提示，注册成功后还会弹出警告；用户可登录后在“我的 → 修改密码”中更换。强密码返回 `passwordSecurity.weak=false`、`passwordSecurity.strength=STRONG` 且不附加警告；
- 前端 `utils/password.js` 与后端使用同一强度规则；注册 response 的 `passwordSecurity` 字段由后端计算，不能仅靠前端绕过提示。

**图像滑动验证码**

- 新公开接口 `GET /api/captcha/slider` 返回 `SliderCaptchaVO`：带缺口的背景图 `backgroundImage`、待拖动拼图块 `puzzleImage`（均为 PNG data URL）、`captchaId`、尺寸、`puzzleY`、`maxOffset` 和有效期；接口不返回目标横坐标；
- `SliderCaptchaService` 使用 `SecureRandom` 生成目标位置与背景纹理，服务端内存保存验证码 120 秒；验证允许 ±6 像素误差，且每个 `captchaId` 只能被消费一次（成功或失败都会失效），避免重放；过期的验证码返回 400“滑动验证已失效，请刷新后重试”；
- 前端 `components/SliderCaptcha.vue` 用原生 range 滑块驱动拼图块水平移动，支持“换一张”；`Register.vue` 和“我的 → 注销账户”弹窗复用该组件；
- 注册时必须先获取有效验证码，并在 `POST /api/user/register` 的请求体中回传 `captchaId` 与 `captchaX`；服务端在检查用户名唯一性之前验证并消费验证码，避免不通过验证就枚举账号；注销账户同样要求 `captchaId` 与 `captchaX`；
- 登录环节仍只校验账号密码与账号状态（不含验证码），以保持既有客户端兼容；验证码只用于注册与账户注销等敏感操作。

**“我的”与注销账户**

- 新增登录后页面 `/me`（`views/Profile.vue`，顶部导航与用户菜单“我的”），展示账号资料，并提供“修改密码”和“注销账户”入口；
- `PUT /api/user/password`：登录用户提交 `oldPassword`、`newPassword`；校验原密码后更新 BCrypt 密文，返回 `PasswordSecurityVO`。弱新密码仍可修改成功，但 `Result.message` 与 `data.weak=true` 给出安全性警告；
- `DELETE /api/user/account`：需要登录、当前账号的登录密码、`captchaId`、`captchaX`。Service 依次校验滑动验证码、账号存在且启用、非 ADMIN、密码正确、没有 `PENDING`/`ACCEPTED`/`DELIVERING` 进行中订单；管理员账号不支持自助注销，存在进行中订单返回 409；
- 注销采用**物理删除**：校验通过后，在同一事务内删除该用户发出的全部联系消息、该用户作为发布方或接单跑腿员的全部订单（订单轨迹、评价、订单联系消息随外键级联删除；其他用户订单轨迹中的操作人引用由外键置空），再删除该用户作为评价人或被评价人的剩余评价，最后 `DELETE FROM sys_user WHERE id=?`。数据库不再保留用户行、昵称、电话、头像、密码、历史订单、轨迹、评价或联系消息；原用户名可重新注册，联系电话也可以再次使用；
- `AccountStatusInterceptor` 在每个受保护请求中按 token 的 `userId` 查询数据库；物理删除用户行后，旧 JWT 在下次请求时得到 401“账号已注销，请重新登录”，被禁用账号得到 403“账号已被禁用”；因此前端注销成功后会清除本地登录态并跳转登录页；
- 前端“我的”页面的注销弹窗包含登录密码输入框和滑动验证码，失败时自动刷新验证码；管理员页面上注销按钮禁用并提示不支持自助注销。

**数据库与迁移**

- 新版 `sql/init.sql` 与 `backend/src/test/resources/schema-test.sql` 的 `sys_user` 表**不再包含** `deleted`、`deleted_at` 字段，注销直接物理删除用户行；
- 已执行过旧版 `migration_20261220_account_security.sql` 的数据库，请继续执行 [sql/migration_20261220_admin_contact.sql](sql/migration_20261220_admin_contact.sql) 和 [sql/migration_20261220_hard_delete_account.sql](sql/migration_20261220_hard_delete_account.sql)。后者会清理旧版逻辑注销留下的账号及其订单、评价、联系消息和轨迹引用，并移除 `deleted`、`deleted_at` 字段及约束；全新安装直接执行 `init.sql` 即可。

### 11. 管理员更改订单状态

管理员可在订单总览中点击“改状态”，选择任意有效目标状态（`PENDING`、`ACCEPTED`、`DELIVERING`、`DONE`、`REVIEWED`、`CANCELLED`）并确认：

- 接口：`PUT /api/admin/order/{id}/status`，请求体 `{"status":"CANCELLED"}`，仅 `ADMIN` 可调用，成功返回统一的 `Result<OrderDetailVO>`；
- Service 使用 `SELECT ... FOR UPDATE` 锁定订单；目标状态与当前状态相同时幂等返回详情，不新增轨迹或版本；状态变化时更新 `status` 并把 `version` 加 1；
- 管理员调整不受普通 `OrderStatus.canTransfer` 状态机限制，通过 `recordAdminTrack` 写入 `管理员调整订单状态：<原状态> → <目标状态>` 轨迹，`operator_id` 为当前管理员用户 ID；
- 目标状态为 `DONE` 或 `REVIEWED` 时，自动补齐缺失的 `publisher_confirm_time`、`runner_confirm_time`；该接口只更改订单状态，不自动生成评价、不修改信誉分，也不改动发布方/接单方和照片；
- 普通用户接口仍完全遵守状态机；对应回归见 `AdminOrderStatusIntegrationTest`。

### 12. 成为接单方必须提供电话，管理员可驳回申请

- 注册 `role=RUNNER` 时 `phone` 必填，缺少电话返回 400“注册跑腿员必须提供电话”；注册后仍为已认证跑腿员，电话写入 `sys_user.phone`；
- 普通用户调用 `POST /api/user/runner/apply` 时可提交 `{"phone":"..."}`；若用户资料中已有电话也可不重复提交，缺少电话返回 400“申请成为跑腿员必须提供电话”。提交成功后 `cert_status=1`（待审核）并保存电话；
- 管理员调用 `PUT /api/admin/runner/{id}/cert`：`pass=true` 通过前会检查申请人的电话，缺少电话返回 400；`pass=false` 驳回申请，将角色保留为 `USER`、`cert_status=3`、保留已填电话，申请人可重新申请；
- 管理员调用 `PUT /api/admin/user/{id}/role` 把用户设为 `RUNNER` 时同样检查电话，缺少电话返回 400；
- 前端 `utils/runnerApply.js` 会在资料无电话时弹出输入框收集联系电话，`Hall.vue` 与顶部用户菜单的“申请跑腿员”入口共用；管理员 `RunnerAudit.vue` 的待审核列表展示电话并提供“通过/驳回”按钮；
- 对应回归见 `RunnerApplicationIntegrationTest`（电话要求、申请、驳回、重新申请、通过，以及历史遗留无电话申请的拦截）。

### 13. 发布方、接单方联系管理员

- 新增 `contact_message` 表保存留言、管理员回复、处理状态（`PENDING`/`REPLIED`）、回复管理员和回复时间；发布方或当前接单跑腿员都可以就自己参与的订单给管理员留言，也可不关联订单提交一般咨询；
- `POST /api/contact`（USER/RUNNER）：`content` 必填且最多 500 字；`orderId` 可选，不为空时当前用户必须是该订单发布方或接单跑腿员，否则返回 403“只能就自己参与的订单联系管理员”；
- `GET /api/contact/my`（USER/RUNNER）：查询当前用户自己的留言及管理员回复，可按 `orderId` 筛选；普通用户之间相互不可见；
- `GET /api/admin/contact/list`（ADMIN）：分页查询全部留言，支持 `status=PENDING/REPLIED` 筛选，待回复优先；`PUT /api/admin/contact/{id}/reply`（ADMIN）提交 `{"reply":"..."}` 保存回复、回复管理员与时间，并把状态置为 `REPLIED`；
- 前端订单详情页在发布方或当前接单跑腿员身份下显示“联系管理员”按钮，弹出 `ContactAdminDialog.vue` 可填写留言、查看自己的历史留言及管理员回复；顶部用户菜单也提供一般“联系管理员”入口；管理后台新增 `/admin/contacts` 菜单与 `ContactMessages.vue` 列表/回复弹窗；
- 留言内容、回复内容均最多 500 字；留言响应和列表字段为 `id、userId、username、nickname、userRole、orderId、orderNo、content、reply、status、repliedBy、repliedByName、repliedAt、createTime`；
- 对应回归见 `ContactAdminIntegrationTest`；注销账户相关回归同时验证订单、评价、轨迹和联系消息的级联物理删除。

## 五、目录结构树

> 以下为关键目录与文件（节选），省略部分重复的 DTO/VO/测试类文件。

```text
campus-runner/
├── backend/
│   ├── Dockerfile                              # 多阶段构建：Maven + JDK 21 打包 → Temurin 21 JRE 运行
│   ├── .dockerignore
│   ├── pom.xml                                 # Spring Boot、MyBatis、MySQL、JWT、BCrypt、Knife4j/springdoc、H2(test)
│   └── src/
│       ├── main/
│       │   ├── java/com/campus/runner/
│       │   │   ├── CampusRunnerApplication.java
│       │   │   ├── annotation/
│       │   │   │   └── RequireRole.java         # 类/方法级角色权限注解
│       │   │   ├── common/                      # Result、ResultCode、PageResult、BizException、GlobalExceptionHandler
│       │   │   ├── config/                      # CORS、Jackson、PasswordEncoder、WebMvc（含 /uploads 映射）、SchedulingConfig、OpenAPI
│       │   │   ├── controller/                  # 用户/验证码/任务类型/订单/评价/图片上传/管理员 Controller
│       │   │   ├── dto/                         # 请求参数对象
│       │   │   ├── entity/                      # SysUser、TaskType、OrderTask、OrderTrack、Review、ContactMessage
│       │   │   ├── enums/
│       │   │   │   └── OrderStatus.java         # 订单状态枚举与 canTransfer 状态机
│       │   │   ├── interceptor/
│       │   │   │   ├── JwtInterceptor.java      # JWT 解析、用户属性注入、@RequireRole 校验
│       │   │   │   └── AccountStatusInterceptor.java # 注销/禁用账号的旧 token 实时拦截
│       │   │   ├── mapper/                      # MyBatis Mapper 接口（含 StatsMapper）
│       │   │   ├── service/
│       │   │   │   └── impl/                    # 业务实现：状态机、乐观锁、评价、统计、图片上传、超时取消、信誉分等
│       │   │   ├── task/
│       │   │   │   └── OrderTimeoutCancelJob.java # @Scheduled 超时订单自动取消
│       │   │   ├── util/
│       │   │   │   └── JwtUtil.java             # JWT 签发与解析
│       │   │   └── vo/                          # 返回给前端的视图对象（含 UploadVO）
│       │   └── resources/
│       │       ├── application.yml              # 数据源、MyBatis、JWT、multipart、上传目录、超时自动取消、springdoc 配置（支持环境变量覆盖）
│       │       └── mapper/                      # 7 个 MyBatis XML（订单、轨迹、评价、联系消息、用户、类型、统计）
│       └── test/
│           ├── java/com/campus/runner/
│           │   ├── common/                      # Result、PageResult、BizException 等单元测试
│           │   ├── enums/                       # OrderStatus 状态机单元测试
│           │   ├── integration/                 # Auth/Captcha/AccountDeletion/Order/Review/Upload/OrderTimeout/CreditScore/AdminOrderStatus/ContactAdmin/RunnerApplication/OpenApi 集成测试
│           │   ├── interceptor/                 # JwtInterceptor 测试
│           │   ├── mapper/                      # Mapper XML 结构检查
│           │   └── util/                        # JwtUtil 测试
│           └── resources/
│               ├── application-test.yml         # test profile（H2 + 测试上传目录 + 关闭真实调度）
│               └── schema-test.sql              # H2 测试表结构
├── frontend/
│   ├── Dockerfile                              # 多阶段构建：Node 22 构建 → Nginx 1.27 托管
│   ├── .dockerignore
│   ├── nginx.conf                              # SPA 路由回退与 /api、/uploads、接口文档反向代理
│   ├── package.json / package-lock.json
│   ├── vite.config.js                           # Vue 插件、Element Plus 按需引入、/api 与 /uploads 代理、5173 端口
│   ├── index.html
│   ├── public/
│   │   └── favicon.svg
│   └── src/
│       ├── api/                                 # user.js、captcha.js、order.js、taskType.js、review.js、contact.js、admin.js、upload.js
│       ├── components/
│       │   ├── PhotoUpload.vue                  # el-upload 图片上传、缩略图与大图预览
│       │   ├── ContactAdminDialog.vue           # 联系管理员：提交留言、查看自己的留言与管理员回复
│       │   ├── ReviewDialog.vue                 # 星级 + 文字评价弹窗（支持匿名评价）
│       │   └── SliderCaptcha.vue                # 图像滑动验证码：拼图块拖动与刷新
│       ├── layouts/
│       │   ├── Layout.vue                       # 用户端顶部导航布局
│       │   └── AdminLayout.vue                  # 管理端侧边菜单布局
│       ├── router/index.js                      # 路由定义与登录/ADMIN 守卫
│       ├── stores/user.js                       # Pinia 用户状态与持久化
│       ├── utils/                               # request.js（Axios 封装）、dict.js（状态/角色字典）、password.js（密码强度规则）、runnerApply.js（申请时收集联系电话）
│       ├── views/
│       │   ├── Login.vue / Register.vue         # 登录、注册
│       │   ├── Hall.vue                         # 任务大厅
│       │   ├── Publish.vue                      # 发布订单（含快递单照片上传）
│       │   ├── OrderDetail.vue                  # 订单详情、时间线、凭证预览、配送照片上传、联系管理员
│       │   ├── MyOrders.vue                     # 我的订单：跑腿员默认“我接的单”，其他角色默认“我发布的”
│       │   ├── Profile.vue                      # “我的”：账号信息、修改密码、注销账户
│       │   └── admin/                           # Dashboard、UserManage、RunnerAudit、OrderOverview、ContactMessages
│       ├── App.vue
│       ├── main.js
│       └── style.css
├── docs/
│   ├── DEPLOYMENT.md                            # Docker Compose 部署、运维与故障排查说明
│   ├── TESTING.md                               # 测试说明、用例结果、潜在问题清单
│   └── screenshots/                             # 功能截图目录（当前为占位，待补充）
├── sql/
│   ├── init.sql                                 # 建库、建表、索引、CHECK、外键、测试账号和任务类型
│   ├── migration_20261215_order_photos.sql      # 旧库升级：增加快递单/送达照片字段
│   ├── migration_20261220_delivery_confirmation.sql  # 旧库升级：增加双方确认送达时间并归一化信誉分
│   ├── migration_20261220_account_security.sql  # 旧库升级：增加账户注销标记与注销时间
│   ├── migration_20261220_anonymous_review.sql  # 旧库升级：review 增加匿名评价标记
│   ├── migration_20261220_admin_contact.sql     # 旧库升级：新增发布方/接单方联系管理员消息表
│   └── migration_20261220_hard_delete_account.sql # 旧库升级：清理旧逻辑注销数据并移除 deleted/deleted_at
├── README.md
├── docker-compose.yml                           # MySQL + 后端 + Nginx 三服务编排
├── .env.example                                 # 部署环境变量模板
└── .gitignore
```

## 六、环境要求

| 环境 | 版本要求 | 说明 |
| --- | --- | --- |
| JDK | **21** | 项目使用 `switch` 表达式、record 等 Java 21 能力 |
| Maven | **3.9+** | 用于后端依赖管理与构建 |
| MySQL | **8** | 建议 8.0.16+，项目使用 CHECK 约束；字符集 utf8mb4 |
| Node.js | **18+** | 建议使用 20.19+ 或 22.12+；`frontend/package.json` 中 `engines.node` 声明为 `^20.19.0 || >=22.12.0`，Vite 8 构建请以该版本为准 |
| npm | 随 Node.js 安装 | 前端包管理 |
| 浏览器 | Chrome / Edge / Firefox 等现代浏览器 | 访问前端页面 |
| Docker（可选） | Docker Engine 24+ / Compose v2 | 使用一键部署时需要；本地开发可不安装 |

其他要求：

- 本机需能访问 `8080`（后端）和 `5173`（前端）端口；
- 导入 `sql/init.sql` 的 MySQL 账号需要具备建库、建表和插入数据的权限；
- 后端进程需要对上传目录有写权限（`app.upload.dir` 默认值为 `upload`，相对于后端启动目录）；
- 也可以使用 Docker Compose 一键启动 MySQL、后端与 Nginx 前端，见“十一、Docker 部署”；
- 后端自动化测试使用 `test` profile 和 H2 内存数据库，运行测试不要求本机已启动 MySQL。

## 七、启动步骤

完整顺序可概括为：

```text
导入 sql/init.sql → cd backend && mvn spring-boot:run → cd frontend && npm i && npm run dev
```

除本地开发启动外，也支持通过 Docker Compose 一键启动 MySQL、后端和 Nginx 前端，见“十一、Docker 部署”。

具体步骤如下。

### 1. 初始化数据库

确认 MySQL 服务已启动，在项目根目录执行：

```bash
mysql -u root -p < sql/init.sql
```

`sql/init.sql` 会创建 `campus_runner` 数据库、6 张业务表、索引、外键、CHECK 约束，并写入任务类型和 3 个演示账号。该脚本会先删表再重建，重复执行会清空这 6 张表的已有数据，请勿在有重要数据的库上直接执行。

如果数据库已经用旧版 `init.sql` 初始化并希望保留现有数据，不要重新执行 `init.sql`，请按顺序执行尚未执行过的升级脚本（已执行过的请跳过，不要重复执行）：

```bash
mysql -u root -p < sql/migration_20261215_order_photos.sql
mysql -u root -p < sql/migration_20261220_delivery_confirmation.sql
mysql -u root -p < sql/migration_20261220_account_security.sql
mysql -u root -p < sql/migration_20261220_anonymous_review.sql
mysql -u root -p < sql/migration_20261220_admin_contact.sql
mysql -u root -p < sql/migration_20261220_hard_delete_account.sql
```

其中 `migration_20261220_delivery_confirmation.sql` 为订单表增加 `publisher_confirm_time`、`runner_confirm_time` 两个确认时间字段，把升级前已经处于 `DONE` / `REVIEWED` 的订单回填为双方已确认，并把历史版本可能超过 100 的信誉分归一化为 100。旧数据中的评价记录不会删除；新的评价规则由后端强制校验。
`migration_20261220_account_security.sql` 是旧版注销流程的历史脚本（增加 `deleted`、`deleted_at`），按顺序继续执行后面的迁移即可；`migration_20261220_hard_delete_account.sql` 会清理旧版逻辑注销账号并移除这两个字段及约束。已执行过任一脚本请跳过，不要重复执行。
`migration_20261220_anonymous_review.sql` 为评价表增加 `anonymous` 字段（默认 0，历史评价保持展示发布方昵称）；新提交的评价可选择匿名展示。
`migration_20261220_admin_contact.sql` 新建 `contact_message` 表，用于发布方/接单方联系管理员及管理员回复。

如果本机 MySQL 的账号、密码或地址与默认配置不同，请修改 `backend/src/main/resources/application.yml`：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/campus_runner?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true
    username: root          # 按本机情况修改
    password: 123456        # 按本机情况修改
```

`application.yml` 支持通过 `SPRING_DATASOURCE_URL`、`SPRING_DATASOURCE_USERNAME`、`SPRING_DATASOURCE_PASSWORD`、`JWT_SECRET`、`APP_UPLOAD_DIR`、`APP_ORDER_AUTO_CANCEL_*` 等环境变量覆盖默认配置；Docker 部署时由 Compose 注入这些变量。

### 2. 启动后端

在项目根目录打开一个终端，执行：

```bash
cd backend
mvn spring-boot:run
```

看到日志 `Started CampusRunnerApplication` 后，后端服务就绪，默认地址为 `http://localhost:8080`。

接口文档随后即可访问（无需登录）：Knife4j `http://localhost:8080/doc.html`、Swagger UI `http://localhost:8080/swagger-ui.html`、OpenAPI JSON `http://localhost:8080/v3/api-docs`。需要调试受保护接口时，先调用登录接口获取 token，再在文档页面点击 **Authorize** 填入 token。

`application.yml` 中的 `app.order.auto-cancel` 控制超时订单自动取消任务；默认开启、每 60 秒扫描一次，宽限期 X 默认 30 分钟。测试 profile 中该任务关闭，测试类直接调用取消服务验证逻辑。

### 3. 启动前端

在项目根目录另开一个终端，执行：

```bash
cd frontend
npm i
npm run dev
```

浏览器访问 `http://localhost:5173`。Vite 会把 `/api` 开头的接口请求代理到 `http://localhost:8080`，同时把 `/uploads` 代理到后端，以便展示上传的图片；因此请先启动后端，再浏览前端页面。后端默认把上传文件保存到启动目录下的 `upload/` 目录（在 `backend` 目录执行 `mvn spring-boot:run` 时通常为 `backend/upload/`）。

### 4. 启动后验证

1. 使用下面的默认账号登录；
2. 用 `student` 发布一笔订单，可上传一张快递单照片并点击缩略图预览；
3. 用 `runner01` 浏览任务大厅并抢单，在“开始配送”弹窗中可上传送达照片并预览；
4. 切回 `student` 点击“确认收货”，再用 `runner01` 点击“确认送达”（双方都确认后订单才变为 `DONE`）；最后由 `student` 评价跑腿员（`runner01` 不能评价发布方）；
5. 打开注册页：先拖动滑块对齐拼图缺口，再填写账号；使用弱密码时注册页会实时提示强度较低，注册成功后还会弹窗提示，可登录后在“我的”中修改密码；
6. 用任意 USER 或 RUNNER 账号打开顶部“我的”（`/me`），可查看账号信息、修改密码；注销账户需输入登录密码并在弹窗中再次完成滑动验证（管理员账号不支持自助注销）；
7. 用 `admin` 登录管理后台，查看用户管理、跑腿员审核、订单总览和数据看板。

### 5. 自动化测试与构建检查（可选）

```bash
# 后端测试：使用 H2 测试 profile，不依赖本机 MySQL
cd backend
mvn test

# 前端生产构建
cd frontend
npm run build
```

当前后端完整测试套件共 72 个用例（28 个单元测试 + 44 个 MockMvc 集成测试），覆盖注册/登录、滑动验证码、弱密码警告与密码修改、账户注销物理删除及旧 token 失效、JWT、RBAC、401/403、发单、任务大厅接单后保留任务信息与完成后退出大厅、乐观锁并发抢单、非法状态流转、越权取消/确认、双方确认送达与发布方先确认默认送达、仅发布方评价跑腿员与匿名评价、管理员更改订单状态、跑腿员申请必须提供电话与管理员驳回/通过、发布方与接单方联系管理员及管理员回复、信誉分 0～100 上下限及低于 60 分停止接单、图片上传、静态图片访问、快递单/送达照片绑定与订单详情回显、超时订单自动取消与系统轨迹、取消/超时扣分和大厅信誉分展示，以及 OpenAPI 接口文档元数据、JWT 安全方案和 Knife4j/Swagger UI 可访问性。详细测试用例、真实 MySQL 接口回归结果及潜在改进点见 [docs/TESTING.md](docs/TESTING.md)。

## 八、默认测试账号

以下账号由 `sql/init.sql` 初始化，密码在数据库中以 BCrypt 密文保存：

| 账号 | 密码 | 角色 | cert_status | 账号状态 | 用途 |
| --- | --- | --- | --- | --- | --- |
| `admin` | `admin123` | `ADMIN` | 0 | 1（正常） | 登录管理后台：用户管理、跑腿员审核、订单总览、数据统计 |
| `student` | `student123` | `USER` | 0 | 1（正常） | 发布/取消订单、确认收货、评价跑腿员、申请跑腿员 |
| `runner01` | `runner123` | `RUNNER` | 2（已认证） | 1（正常） | 浏览大厅、抢单、开始配送、确认送达、我接的单；不能评价发布方 |

> 说明：上述密码仅用于课程演示，部署到真实环境前请修改默认密码并替换 JWT 密钥；`cert_status=2` 表示跑腿员认证已通过，可以抢单和配送。演示密码本身不满足新的强密码建议，仅用于登录演示；新注册用户会收到密码安全性提示。管理员账号可修改密码，但不支持自助注销账户。

## 九、接口清单

全部 36 个业务接口均已添加 OpenAPI 注解，后端启动后可通过 Knife4j `http://localhost:8080/doc.html`、Swagger UI `http://localhost:8080/swagger-ui.html` 或 OpenAPI JSON `http://localhost:8080/v3/api-docs` 查看和在线调试；文档的详细说明见“四、核心设计亮点 → OpenAPI 交互式接口文档”。

### 通用约定

- Base URL：`http://localhost:8080/api`；
- Docker Compose 部署时通过 Nginx 访问，默认 API 基址仍为 `http://localhost:8080/api`（端口由 `WEB_PORT` 决定）；Nginx 只做反向代理，不改写路径，也不改变统一 `Result` 响应结构；
- 接口文档：Knife4j `/doc.html`、Swagger UI `/swagger-ui.html`、OpenAPI JSON `/v3/api-docs`；除公开的注册、登录、滑动验证码接口外，其余接口在文档中标注 `BearerAuth`，点击 **Authorize** 填入登录返回的 token 即可调试；
- 除注册、登录和 `GET /api/captcha/slider` 外，所有接口都需要在请求头携带 `Authorization: Bearer <token>`；
- 图片上传接口使用 `multipart/form-data`，文件字段名为 `file`；成功后返回 `url`（形如 `/uploads/<uuid>.<ext>`），该 URL 可通过 `http://localhost:8080` 加路径直接访问；
- 统一响应格式：

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {}
}
```

  `code` 为业务码，与 HTTP 状态码保持一致：200 成功、400 参数错误、401 未登录/令牌无效、403 无权限、404 资源不存在、405 请求方法不支持、409 业务冲突、500 服务器内部错误；
- 分页接口返回的 `data` 中包含 `total`、`list`、`pageNum`、`pageSize`；
- “登录用户”指 `USER`、`RUNNER`、`ADMIN` 中任一已登录账号；`@RequireRole` 的角色校验之外，Service 还会做订单归属、订单参与方、跑腿员认证状态等业务校验。

### 接口列表（共 36 个）

| 模块 | 方法 | 路径 | 说明 | 所需角色 |
| --- | --- | --- | --- | --- |
| 用户 | POST | `/api/user/register` | 用户注册：需提交有效 `captchaId`、`captchaX`；用户名唯一、密码可重复；role 缺省 USER，支持 USER/RUNNER（注册 RUNNER 时 phone 必填），禁止注册 ADMIN；弱密码仍可注册，但返回 `passwordSecurity` 与警告信息 | 公开 |
| 用户 | POST | `/api/user/login` | 账号密码登录，返回 JWT 与用户信息 | 公开 |
| 用户 | GET | `/api/user/info` | 查询当前登录用户信息 | 登录用户 |
| 用户 | PUT | `/api/user/profile` | 修改当前用户昵称、手机号、头像 | 登录用户 |
| 用户 | PUT | `/api/user/password` | 修改登录密码：提交 `oldPassword`、`newPassword`；校验原密码后更新并返回新密码的 `PasswordSecurityVO`（弱新密码会警告） | 登录用户 |
| 用户 | DELETE | `/api/user/account` | 注销当前账户：提交登录密码、`captchaId`、`captchaX`；管理员不支持、有进行中订单返回 409；注销会物理删除该用户及关联的订单、轨迹、评价、联系消息，旧 token 立即失效 | 登录用户（仅 USER、RUNNER） |
| 用户 | POST | `/api/user/runner/apply` | 提交跑腿员认证申请（`cert_status=1`）；可传 `phone` 或在资料中已有电话，未提供电话返回 400；管理员可用 `pass=false` 驳回申请 | USER |
| 任务类型 | GET | `/api/task-type/list` | 查询任务类型列表，供发单页和筛选使用 | 登录用户 |
| 验证码 | GET | `/api/captcha/slider` | 获取图像滑动验证码：返回背景图、拼图块（PNG data URL）、`captchaId`、尺寸和 `maxOffset`；120 秒有效、一次性消费，不返回目标位置 | 公开 |
| 文件上传 | POST | `/api/upload/image` | multipart 上传图片，字段 `file`；仅支持 JPG/PNG/GIF/WebP、单张最多 5MB，保存到本地上传目录并返回 URL | 登录用户 |
| 订单 | POST | `/api/order` | 发布订单，初始状态为 PENDING，并写入创建轨迹；可传 `waybill_photo` 保存快递单照片 URL | USER、RUNNER |
| 订单 | GET | `/api/order/hall` | 任务大厅：返回所有进行中且排除自己发布的订单（PENDING、ACCEPTED、DELIVERING），接单后仍保留任务摘要信息；双方确认完成变为 DONE 后订单退出大厅（REVIEWED、CANCELLED 也不展示），但保留在“我的订单”中；仅 PENDING 可抢单；支持 `task_type_id`、`sortBy`、`sortOrder`、分页；每条订单包含 `publisherCreditScore` | 登录用户 |
| 订单 | GET | `/api/order/my-published` | 查询我发布的订单，支持状态筛选和分页 | USER、RUNNER |
| 订单 | GET | `/api/order/my-taken` | 查询我接的单，支持状态筛选和分页；接单跑腿员的前端“我的订单”默认展示此页签 | RUNNER（已认证且启用） |
| 订单 | GET | `/api/order/{id}` | 订单详情、轨迹、双方确认送达时间（`publisherConfirmTime`、`runnerConfirmTime`）和评价信息 | 登录用户（发布方、接单方或 ADMIN） |
| 订单 | PUT | `/api/order/{id}/cancel` | 取消订单；PENDING 可直接取消，ACCEPTED 必须传 `reason` | USER、RUNNER（仅发布方） |
| 订单 | PUT | `/api/order/{id}/grab` | 抢单；使用 `status=PENDING` + `version` 乐观锁；信誉分低于 60 返回 403 并暂停接单 | RUNNER（已认证、启用、信誉分 ≥ 60，且不能抢自己的订单） |
| 订单 | PUT | `/api/order/{id}/deliver` | 开始配送，ACCEPTED → DELIVERING；请求体可选，可传 `delivery_photo` 保存送达照片 URL | RUNNER（当前接单跑腿员） |
| 订单 | PUT | `/api/order/{id}/confirm` | 双方确认送达：发布方调用表示确认收货、接单跑腿员调用表示确认送达；跑腿员先确认时保持 DELIVERING，待发布方确认后 DONE；发布方先确认时系统默认送达完成并自动补记跑腿员确认时间，直接 DONE，无需跑腿员再次确认；响应中的 `publisherConfirmTime`、`runnerConfirmTime` 记录确认时间 | USER、RUNNER（仅订单发布方或当前接单跑腿员） |
| 评价 | POST | `/api/review` | 发布方评价接单跑腿员，body 包含 `order_id`、`score`、`content`，可选 `anonymous`（默认 false，true 为匿名评价）；订单必须 DONE，每单一次；提交后订单变为 REVIEWED 并按 `score-3` 调整跑腿员信誉分（0～100） | 登录用户（仅订单发布方；跑腿员不能评价发布方） |
| 评价 | GET | `/api/review/order/{id}` | 查询某订单的评价（当前为发布方评价跑腿员，兼容历史评价数据）；匿名评价返回 `anonymous=true`、`reviewerId=null`、`reviewerNickname=匿名用户` | 登录用户 |
| 联系管理员 | POST | `/api/contact` | 发布方或接单方联系管理员：提交 `content`（必填，最多500字），可传 `orderId` 关联自己参与的订单，非参与方返回 403；成功返回留言对象（含状态 PENDING） | USER、RUNNER |
| 联系管理员 | GET | `/api/contact/my` | 查看当前用户自己的联系管理员记录及管理员回复，可用 `orderId` 筛选；倒序返回列表 | USER、RUNNER |
| 管理员-用户 | GET | `/api/admin/user/list` | 用户分页列表，支持 `role`、`username` 模糊筛选 | ADMIN |
| 管理员-用户 | PUT | `/api/admin/user/{id}/status` | 启用/禁用用户，body 传 `status`（1/0） | ADMIN |
| 管理员-用户 | PUT | `/api/admin/user/{id}/role` | 调整用户角色，同步 `cert_status`；设为 RUNNER 时用户必须已有联系电话，否则返回 400 | ADMIN |
| 管理员-审核 | GET | `/api/admin/runner/pending` | 查询待审核跑腿员列表 | ADMIN |
| 管理员-审核 | PUT | `/api/admin/runner/{id}/cert` | 审核跑腿员认证，body 传 `pass`（true 通过 / false 驳回）；驳回后保留 USER 角色与电话供重新申请，通过前校验电话必填 | ADMIN |
| 管理员-订单 | GET | `/api/admin/order/list` | 全平台订单总览，支持 `status`、`startTime`、`endTime`、分页 | ADMIN |
| 管理员-订单 | PUT | `/api/admin/order/{id}/status` | 管理员更改订单状态，body 传 `status`（任意有效订单状态）；不受普通状态机限制，写管理员轨迹、版本号加1；DONE/REVIEWED 自动补齐确认时间 | ADMIN |
| 管理员-联系消息 | GET | `/api/admin/contact/list` | 管理员查看联系消息，可按 `status`（PENDING/REPLIED）筛选，支持分页，待回复优先 | ADMIN |
| 管理员-联系消息 | PUT | `/api/admin/contact/{id}/reply` | 管理员回复留言，body 传 `reply`（必填，最多500字）；保存回复管理员、回复时间并将状态置为 REPLIED | ADMIN |
| 管理员-统计 | GET | `/api/admin/stats/overview` | 平台汇总指标：用户数、跑腿员数、订单数、完成率、交易额等 | ADMIN |
| 管理员-统计 | GET | `/api/admin/stats/task-type-dist` | 各任务类型订单数量分布，用于饼图 | ADMIN |
| 管理员-统计 | GET | `/api/admin/stats/daily-orders?days=7` | 最近 N 天每日订单量，`days` 范围为 1～30 | ADMIN |
| 管理员-统计 | GET | `/api/admin/stats/runner-rank?limit=10` | 跑腿员接单量排行，`limit` 范围为 1～100 | ADMIN |

补充：`AdminUserController`、`RunnerAuditController`、`AdminOrderController`、`AdminContactController`、`StatsController` 都在类级别使用 `@RequireRole({"ADMIN"})`；管理员不能禁用自己，也不能降级自己。图片上传接口返回的 `url` 在订单中保存为相对路径，图片本身由 `/uploads/**` 静态资源映射提供；如需完整地址可直接使用上传响应中的 `fullUrl`。接口权限实现细节和测试覆盖可在 `backend/src/main/java/com/campus/runner/controller/`、`backend/src/main/java/com/campus/runner/controller/UploadController.java`、`backend/src/main/java/com/campus/runner/interceptor/JwtInterceptor.java` 以及 [docs/TESTING.md](docs/TESTING.md) 中查看。

超时订单自动取消由后台 `@Scheduled` 任务 `OrderTimeoutCancelJob` 调度执行，不暴露 HTTP 接口，任务实现细节见“四、核心设计亮点 → 超时订单自动取消”。

送达确认与评价规则复用既有接口，不新增 HTTP 接口：`PUT /api/order/{id}/confirm` 由发布方或接单跑腿员调用；若发布方先确认收货，系统默认送达完成并自动补记跑腿员确认时间，订单直接进入 `DONE`；若跑腿员先确认送达，仍需等待发布方确认收货。`POST /api/review` 仅允许发布方调用。订单详情响应包含 `publisherConfirmTime`、`runnerConfirmTime`。

前端“我的订单”页签按角色默认选中：`RUNNER` 进入“我的订单”默认展示“我接的单”（调用 `GET /api/order/my-taken`，页签顺序也将“我接的单”排在前），仍可手动切换到“我发布的”；`USER` / `ADMIN` 默认展示“我发布的”。发单成功后的跳转使用 `/my?tab=published` 保留明确选择，`?tab=taken` 可直达我接的单。该修复只调整前端页签的默认值与路由同步，不新增接口；响应仍为统一的 `Result{code,message,data}`。

上一轮账号安全新增 3 个接口：`GET /api/captcha/slider`（公开）、`PUT /api/user/password`、`DELETE /api/user/account`；本轮新增管理员改状态 1 个和联系管理员 4 个接口，接口清单现为 **36 个**。注册接口的 `RegisterVO` 在用户信息之外新增 `passwordSecurity`（`strength`、`weak`、`message`、`suggestions`），弱密码会同时体现在 `Result.message` 中。注销和密码接口同样返回统一 `Result{code,message,data}`，失败时 `data=null`；完整接口列表以本节表格和 Knife4j 文档为准。

信誉分字段 `publisherCreditScore` 已补充到任务大厅及订单列表/详情返回对象中，字段值由服务端实时读取 `sys_user.credit_score`，取值范围 0～100；用户自身信誉分仍通过 `GET /api/user/info` 的 `creditScore` 返回。信誉分低于 60 的跑腿员调用 `/api/order/{id}/grab` 获取 HTTP 403、`code=403`、`message=信誉分低于 60，已暂停接单`，接口数量和路径不变。

Docker 部署不会修改 HTTP 接口，接口清单为上述 36 个；Nginx 托管前端静态资源，并将 `/api`、`/uploads` 及接口文档路径转发到后端。

OpenAPI 文档由 springdoc 生成，Knife4j 与 Swagger UI 提供交互式页面；接口文档及其静态资源端点（`/doc.html`、`/swagger-ui.html`、`/swagger-ui/**`、`/webjars/**`、`/v3/api-docs/**`）不计入上述 36 个业务接口。各接口的 OpenAPI 元数据、参数/返回模型和 JWT 安全标注已全部补齐。

## 十、功能截图占位

截图建议统一存放到 `docs/screenshots/`，尺寸建议 1440×900 或 1280×800，浏览器缩放 100%，优先使用演示账号，避免截入真实个人信息。以下每张图为占位说明，提交前替换为实际运行截图并在图下方保留图注。

> **图 1　登录 / 注册页**（建议文件：`docs/screenshots/01-login.png`）
>
> 说明：展示账号密码登录表单、注册入口、注册页的密码强度提示与图像滑动验证码；可同时说明管理员登录后的跳转逻辑。
>
> 截图占位：待补充实际截图。

> **图 2　任务大厅**（建议文件：`docs/screenshots/02-hall.png`）
>
> 说明：展示任务类型 Tab、按“最新发布/报酬最高”排序、订单卡片（取送地址、赏金、期望时间、发布者信誉分）、抢单按钮和分页；已接单/配送中/已完成等状态的订单仍保留在列表中并显示对应状态；可用未认证用户演示“先申请跑腿员”的提示，也可展示信誉分低于 60 的跑腿员被禁用抢单的红色警告。
>
> 截图占位：待补充实际截图。

> **图 3　发布订单页**（建议文件：`docs/screenshots/03-publish.png`）
>
> 说明：展示任务类型、取件地址、送达地址、赏金、期望完成时间、联系方式、备注等表单项，以及快递单照片的 `el-upload` 上传区和缩略图预览。
>
> 截图占位：待补充实际截图。

> **图 4　我的订单**（建议文件：`docs/screenshots/04-my-orders.png`）
>
> 说明：展示“我接的单 / 我发布的”双 Tab（跑腿员默认选中并优先展示“我接的单”，普通用户默认“我发布的”）、状态筛选、`el-table` 列表、不同状态对应的 `el-tag` 颜色和分页。
>
> 截图占位：待补充实际截图。

> **图 5　订单详情与轨迹时间线**（建议文件：`docs/screenshots/05-order-detail.png`）
>
> 说明：展示订单基本信息、当前状态、`el-timeline` 轨迹时间线、快递单照片与送达照片缩略图预览、双方确认收货/送达状态，以及根据发布方/跑腿员身份和订单状态动态显示的取消、开始配送、确认收货/送达、去评价按钮。
>
> 截图占位：待补充实际截图。

> **图 6　发布方评价跑腿员弹窗**（建议文件：`docs/screenshots/06-review-dialog.png`）
>
> 说明：展示发布方在订单到达 `DONE` 后对跑腿员的 `el-rate` 星级评分、文字评价输入框、“匿名发布评价”勾选框和提交按钮；提交后页面刷新，订单进入 `REVIEWED` 并显示该条评价（匿名时显示“匿名用户”和“匿名评价”标签）；跑腿员端不显示评价入口。
>
> 截图占位：待补充实际截图。

> **图 7　管理员数据看板**（建议文件：`docs/screenshots/07-admin-dashboard.png`）
>
> 说明：展示概览指标卡、ECharts 任务类型饼图、近 7 天订单折线图和跑腿员接单排行柱状图。
>
> 截图占位：待补充实际截图。

> **图 8　管理员用户管理**（建议文件：`docs/screenshots/08-user-manage.png`）
>
> 说明：展示按角色/用户名筛选、用户列表、启用/禁用操作以及修改角色弹窗。
>
> 截图占位：待补充实际截图。

> **图 9　跑腿员审核**（建议文件：`docs/screenshots/09-runner-audit.png`）
>
> 说明：展示待审核跑腿员列表和“通过/驳回”操作；通过后用户角色变为 `RUNNER`、`cert_status=2`，可参与抢单配送。
>
> 截图占位：待补充实际截图。

> **图 10　管理员订单总览**（建议文件：`docs/screenshots/10-order-overview.png`）
>
> 说明：展示全平台订单列表、状态与日期范围筛选、分页展示所有订单的能力。
>
> 截图占位：待补充实际截图。

> **图 11　配送时上传送达照片**（建议文件：`docs/screenshots/11-delivery-photo.png`）
>
> 说明：展示跑腿员在“开始配送”弹窗中使用 `el-upload` 上传送达照片、查看缩略图预览，并提交后回到订单详情的流程。
>
> 截图占位：待补充实际截图。

> **图 12　我的 - 账户安全**（建议文件：`docs/screenshots/12-profile-security.png`）
>
> 说明：展示 `/me` 页面的账号信息卡，“账户安全”区域的修改密码入口与注销账户入口，以及注销弹窗中的登录密码、图像滑动验证码和“确认注销”按钮。
>
> 截图占位：待补充实际截图。

## 十一、Docker 部署

项目提供多阶段 Dockerfile 和 Docker Compose 一键部署方案，将 MySQL 8、Spring Boot 后端和 Nginx 托管的前端组合在一起：

| 文件 | 作用 |
| --- | --- |
| `backend/Dockerfile` | 多阶段构建：Maven + JDK 21 打包，Temurin 21 JRE 运行 |
| `backend/.dockerignore` | 排除构建产物、上传文件和 IDE 文件 |
| `frontend/Dockerfile` | 多阶段构建：Node 22 构建 Vue 3 产物，Nginx 1.27 托管 |
| `frontend/.dockerignore` | 排除 `node_modules`、`dist` 等 |
| `frontend/nginx.conf` | SPA 路由回退，将 `/api`、`/uploads` 和接口文档路径反向代理到后端 |
| `docker-compose.yml` | 编排 `mysql`、`backend`、`nginx` 三个服务 |
| `.env.example` | 端口、MySQL 密码、JWT 密钥和定时任务配置模板 |
| `docs/DEPLOYMENT.md` | 完整部署、运维、升级、备份与故障排查说明 |

**快速启动**：

```bash
cp .env.example .env
# 修改 .env 中的 MYSQL_ROOT_PASSWORD、MYSQL_PASSWORD、JWT_SECRET
docker compose up -d --build
docker compose ps
```

Windows PowerShell 可用 `Copy-Item .env.example .env` 复制环境文件。启动完成后访问：

```text
http://localhost:8080
```

接口文档同样通过 Nginx 暴露：`http://localhost:8080/doc.html`（Knife4j）、`http://localhost:8080/swagger-ui.html`（Swagger UI）、`http://localhost:8080/v3/api-docs`（OpenAPI JSON）。

- 默认只暴露 Nginx 的 `${WEB_PORT:-8080}` 到宿主机；MySQL 和后端仅在 Compose 内部网络可达；
- Nginx 托管 `frontend/dist` 静态资源，并将 `/api`、`/uploads`、`/doc.html`、`/webjars/**`、`/swagger-ui.html`、`/swagger-ui/**`、`/v3/api-docs/**` 转发到后端；API 基址为 `http://localhost:${WEB_PORT}/api`，36 个接口及统一 `Result{code,message,data}` 响应保持不变；
- 后端镜像为了让构建更快默认跳过测试；镜像构建前请按“七、启动步骤”执行 `mvn test`（当前 72 个测试全部通过）；
- MySQL 数据持久化在 `mysql_data` 卷，上传图片持久化在 `backend_uploads` 卷；`sql/init.sql` 只在首次创建空数据卷时执行；
- 需要重置演示数据时执行 `docker compose down -v`，然后重新执行 `docker compose up -d --build`（会删除数据库和上传文件）；
- 默认演示账号仍为 `admin/admin123`、`student/student123`、`runner01/runner123`。

完整的变量说明、首次初始化、数据库迁移、备份恢复、日志排查和安全部署建议见 [docs/DEPLOYMENT.md](docs/DEPLOYMENT.md)。
