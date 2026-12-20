# 校园跑腿代取平台测试说明

> 测试日期：2026-12-15（历史接口回归）；最近更新：2026-12-20（任务大厅接单后保留任务信息且完成后退出、确认送达新规则、发布方匿名评价、管理员改订单状态、跑腿员申请电话与审核驳回、联系管理员、注销物理删除，全量自动化回归 72/72 通过）。后端技术栈：JDK 21、Spring Boot 3.5.16、MyBatis、JWT、Knife4j 5.0.0 + springdoc 2.10.2。

## 1. 测试范围与结果摘要

| 测试层次 | 范围 | 结果 |
| --- | --- | --- |
| JUnit + MockMvc 集成测试 | `backend/src/test/java/com/campus/runner/integration`，使用 H2 的 MySQL 兼容模式 | 44 个集成测试通过 |
| 原有后端单元测试 | Result、PageResult、BizException、GlobalExceptionHandler、OrderStatus、JwtUtil、JwtInterceptor、Mapper XML | 28 个测试通过 |
| 完整后端测试套件 | `mvn test` / `mvn clean package` | **72 个测试通过** |
| 真实 MySQL 接口回归（2026-12-15 历史轮次） | 临时 MySQL 8 + Spring Boot JAR，接口级功能/手工回归 | 39 条用例：36 条通过，3 条失败并确认为潜在缺陷（旧规则记录） |

本轮功能回归以真实 MySQL 上的 HTTP 接口测试为主；前端页面未进行浏览器人工点击回归（本轮未新增前端自动化测试）。
所有测试请求都检查了统一响应结构 `{ "code": 状态码, "message": 信息, "data": 数据 }`；MockMvc 集成测试的
`expectOk` / `expectError` 辅助方法同时断言 HTTP 状态码、业务 `code`、`message` 和 `data` 字段。

> 2026-12-15 补充：新增图片上传接口后，通过 `UploadIntegrationTest` 覆盖 multipart 上传、静态访问和订单照片回填，并在真实 MySQL 上完成临时 `upload` 目录的实机验证（上传、落盘、URL 访问、发单/配送照片回填）；下方第 3 节手工用例表仍保留上一轮 39 条接口回归记录。
>
> 2026-12-15 补充：新增超时订单自动取消功能后，`OrderTimeoutIntegrationTest` 覆盖到期取消、轨迹写入、宽限期内不取消和非目标状态保护，并在真实 MySQL 上通过短间隔 `@Scheduled` 调度实机验证自动取消与系统轨迹。
>
> 2026-12-15 补充：新增信誉分规则后，`CreditScoreIntegrationTest` 覆盖取消/超时扣分与大厅 `publisherCreditScore`；真实 MySQL 实机验证还确认了取消 ACCEPTED、取消 PENDING、超时自动取消后的信誉分变化及大厅展示同步更新。
>
> 2026-12-15 补充：集成 Knife4j 5.0.0 + springdoc 2.10.2 后，`OpenApiIntegrationTest` 校验 OpenAPI 3.1 文档中的 28 个业务接口（当前为 36 个）、接口注解、JWT Bearer 安全方案、统一 `Result{code,message,data}` 模型、上传文件字段以及 Knife4j/Swagger UI 文档页在未登录时可访问。
>
> 2026-12-20 补充：按新规则更新自动化回归——送达需发布方确认收货且跑腿员确认送达，评价仅由发布方对跑腿员发起，信誉分限制在 0～100，跑腿员低于 60 分停止抢单。`ReviewIntegrationTest` 覆盖单向评价、`DONE → REVIEWED`、信誉分上限和跑腿员评价被拒；`OrderIntegrationTest` 新增双确认送达用例；`CreditScoreIntegrationTest` 新增 59 分不能抢单、60 分可抢单用例。当时完整 `mvn test` 53/53 通过。
>
> 2026-12-20 账号安全补充：新增 `CaptchaIntegrationTest`（公开获取滑动验证码、图片 data URL、不泄露目标、必须通过一次性验证码才能注册）；扩展 `AuthIntegrationTest`（密码可重复但弱密码提示、强密码无警告、修改密码校验原密码并更新登录密码）；新增 `AccountDeletionIntegrationTest`（旧版逻辑注销、旧 token 401、原用户名可重新注册、错误密码/缺少验证码、进行中订单 409、管理员禁止自助注销）。当时 `OpenApiIntegrationTest` 断言 31 个业务接口，其中 `GET /api/captcha/slider` 为公开接口。当时完整 `mvn test` 为 **62/62 通过**。第 3 节保留 2026-12-15 的历史手工回归表；涉及确认、评价、信誉分和账号安全的旧记录不再代表当前行为，相关新行为以第 2 节和 README 为准。
>
> 2026-12-20 任务大厅补充：接单后任务摘要仍保留在大厅列表；大厅仅返回进行中的订单（PENDING/ACCEPTED/DELIVERING），双方确认完成变为 DONE 后即退出大厅（REVIEWED、CANCELLED 不展示），但仍保留在双方的“我的订单”中。对应断言更新在 `OrderIntegrationTest.acceptedOrderShouldRemainInHallUntilBothPartiesConfirmDone`。
>
> 2026-12-20 匿名评价补充：`review` 新增 `anonymous` 字段（历史数据默认 0），`POST /api/review` 可选 `anonymous=true`；评价创建返回与评价列表会隐藏评价人 ID 与昵称（分别为 null、匿名用户），数据库仍保留真实 `reviewer_id` 用于唯一约束与审计；前端评价弹窗提供“匿名发布评价”勾选。新增 `ReviewIntegrationTest.publisherCanChooseAnonymousReview`。当时完整 `mvn test` 为 **64/64 通过**。
>
> 2026-12-20 本轮补充：确认送达规则调整——发布方先确认收货即默认送达完成并自动补记跑腿员确认时间、直接 `DONE`，无需跑腿员再次确认；跑腿员先确认送达时仍为 `DELIVERING`，等待发布方确认。新增 `AdminOrderStatusIntegrationTest`（管理员强制改状态、轨迹、版本号、确认时间补齐、权限/参数校验）、`RunnerApplicationIntegrationTest`（注册/申请/管理员改角色的电话要求、驳回/重新申请/通过、历史无电话申请拦截）、`ContactAdminIntegrationTest`（发布方与接单方留言、管理员查看回复、角色权限、参数校验）；`AccountDeletionIntegrationTest` 改为验证用户行、订单、轨迹、评价、联系消息的物理删除；`OpenApiIntegrationTest` 现在断言 36 个业务接口。完整 `mvn test` 现为 **72/72 通过**。

## 2. 后端 JUnit + MockMvc 集成测试

### 2.1 测试基础设施

| 文件 | 说明 |
| --- | --- |
| `src/test/resources/application-test.yml` | test profile 数据源、SQL 初始化与测试上传目录配置 |
| `src/test/resources/schema-test.sql` | H2 测试 schema，覆盖 6 张业务表、主键、外键、唯一键和 CHECK 约束 |
| `src/test/java/com/campus/runner/integration/BaseIntegrationTest.java` | 测试基类：清理测试数据、预置用户与任务类型、登录、统一响应断言和请求辅助方法 |

集成测试使用 `@SpringBootTest` + `@AutoConfigureMockMvc` + `@ActiveProfiles("test")`，每个测试方法执行前都会
清理并重新写入固定测试数据（admin、student、student2、runner01、runner02 与 3 个任务类型），因此不依赖外部
MySQL，也不依赖测试执行顺序。H2 仅用于自动化测试；真实 MySQL 的行为另由第 3 节接口回归验证。

H2 已在 `pom.xml` 中以 `test` 作用域引入，不会进入生产 JAR。测试本身不使用 Mockito，`spring-boot-starter-test`
中已排除 `mockito-core` 与 `mockito-junit-jupiter`，避免部分 JDK 环境因 inline mock agent 自附加失败而无法运行测试。

测试 profile 通过 `app.order.auto-cancel.enabled=false` 关闭真实的 `@Scheduled` 调度，测试类直接调用
`OrderTimeoutService`；正常运行时由 `OrderTimeoutCancelJob` 按配置间隔触发，避免测试数据准备期间被定时任务修改。

### 2.2 测试类与覆盖场景

| 测试类 | 测试方法 | 覆盖内容 |
| --- | --- | --- |
| `AuthIntegrationTest` | `registerShouldSucceedAndStoreBcryptPassword` | 注册成功、角色/初始状态、BCrypt 密文保存、接口不返回密码 |
| `AuthIntegrationTest` | `duplicateUsernameShouldReturnConflict` | 用户名重复注册返回 409，数据库不新增用户 |
| `AuthIntegrationTest` | `loginShouldReturnParsableToken` | 登录成功、tokenType、JWT 中 userId 与 role 解析、登录响应不含密码 |
| `AuthIntegrationTest` | `wrongPasswordShouldReturnUnauthorized` | 错误密码返回 HTTP 401 与业务 code=401 |
| `AuthIntegrationTest` | `protectedEndpointWithoutTokenShouldReturnUnauthorized` | 未带 token 访问 `/api/user/info` 与 `/api/order/hall` 返回 401 |
| `AuthIntegrationTest` | `normalUserShouldBeForbiddenFromAdminApi` | 普通 USER 访问管理员用户列表返回 403 |
| `AuthIntegrationTest` | `weakRepeatedPasswordShouldRegisterWithSecurityWarning` | 与其他账号相同的弱密码可以注册，`passwordSecurity.weak=true`、`strength=WEAK` 且 `Result.message`/提示中包含修改建议；BCrypt 密文可匹配该密码 |
| `AuthIntegrationTest` | `strongPasswordShouldRegisterWithoutWarning` | 长度 ≥8 且含大小写字母、数字、特殊字符的密码注册成功，`weak=false`、`strength=STRONG`、无弱密码提示 |
| `AuthIntegrationTest` | `changePasswordShouldValidateOldPasswordAndUpdateLogin` | 原密码错误返回 400；弱新密码修改成功但有警告；旧密码不能登录、新密码可登录；改为强密码后返回 STRONG |
| `CaptchaIntegrationTest` | `sliderCaptchaShouldBePublicAndNotExposeTarget` | 无需登录获取滑动验证码，返回 PNG data URL、尺寸与 `maxOffset`，响应不包含目标横坐标；expiresInSeconds=120 |
| `CaptchaIntegrationTest` | `registerShouldRequireOneTimeValidSliderCaptcha` | 缺少验证码、偏移错误均返回 400；错误尝试和成功注册都会消费验证码，重复使用返回 400“滑动验证已失效” |
| `AccountDeletionIntegrationTest` | `deleteAccountShouldPhysicallyRemoveUserAndFreeUsername` | 注销后 `sys_user` 用户行物理删除、原密码无法登录；旧 token 访问受保护接口返回 401；原用户名可用新密码重新注册且 id 不同 |
| `AccountDeletionIntegrationTest` | `deleteAccountShouldRemoveRelatedOrdersReviewsTracksAndContactMessages` | 已完成并评价订单的发布方注销后，用户行、关联订单、轨迹、评价、订单联系消息全部删除；接单方和管理员用户行保留，接单方“我接的单”清空 |
| `AccountDeletionIntegrationTest` | `deleteAccountShouldRequirePasswordAndSliderCaptcha` | 缺少验证码和密码错误返回 400，账户仍正常；错误尝试后验证码已消费 |
| `AccountDeletionIntegrationTest` | `deleteAccountShouldBeBlockedByActiveOrders` | 存在 PENDING 订单时注销返回 409，账户和订单保持不变 |
| `AccountDeletionIntegrationTest` | `adminShouldNotBeAllowedToDeleteOwnAccount` | 管理员注销返回 403“管理员账号不支持自助注销”，账户保持不变 |
| `OrderIntegrationTest` | `publishHallGrabShouldCompleteNormalFlow` | 发单 → 大厅可见（不含联系方式/备注）→ 抢单成功，轨迹和乐观锁版本正确 |
| `OrderIntegrationTest` | `concurrentGrabOnlyOneRunnerShouldSucceed` | 两个跑腿员并发抢同一订单，只有一个成功、另一个返回 409，订单版本只增加一次 |
| `OrderIntegrationTest` | `pendingOrderConfirmShouldBeRejected` | PENDING 直接 confirm 被状态机拒绝，订单和轨迹不变 |
| `OrderIntegrationTest` | `deliveringOrderShouldRequireBothPartiesConfirmation` | 发布方先确认收货：直接 DONE、自动补记跑腿员确认时间、写“发布方确认收货，默认送达完成”轨迹、无需跑腿员再次确认；跑腿员先确认送达：保持 DELIVERING、重复确认 409，待发布方确认后才 DONE（写“双方确认完成”） |
| `OrderIntegrationTest` | `otherUserCannotCancelOrConfirmPublisherOrder` | 非发布者取消 PENDING、非参与者确认 DELIVERING 均返回 403 |
| `OrderIntegrationTest` | `acceptedOrderShouldRemainInHallUntilBothPartiesConfirmDone` | 抢单后任务摘要（任务类型、发布者、地址、赏金、期望时间、信誉分等）仍在大厅；其他跑腿员不能再次抢单；跑腿员先确认后仍展示；发布方确认完成变为 DONE 后退出大厅但保留在双方“我的订单”；CANCELLED 不展示；联系人/备注不泄露 |
| `UploadIntegrationTest` | `uploadImageShouldStoreFileAndReturnAccessibleUrl` | 登录用户上传 PNG，返回 `/uploads/...` URL，文件保存在测试上传目录，静态资源可读取且内容一致 |
| `UploadIntegrationTest` | `uploadWithoutTokenShouldReturnUnauthorized` | 未携带 token 上传图片返回 401 |
| `UploadIntegrationTest` | `invalidMultipartShouldReturnBadRequest` | 非图片文件、缺少 `file` 字段均返回 400 统一响应 |
| `UploadIntegrationTest` | `publishAndDeliverShouldSupportPhotos` | 发单保存 `waybill_photo`、配送保存 `delivery_photo`，订单详情同时回显两个 URL |
| `OrderTimeoutIntegrationTest` | `expiredPendingAndAcceptedOrdersShouldBeAutoCancelledWithTracks` | 超过 `expect_time + X` 的 PENDING/ACCEPTED 订单自动取消，写入系统轨迹，operator_id 为空，重复扫描幂等 |
| `OrderTimeoutIntegrationTest` | `ordersWithinGracePeriodShouldRemainOpen` | 尚在宽限期内的订单不会被自动取消 |
| `OrderTimeoutIntegrationTest` | `deliveringOrderShouldNotBeAutoCancelled` | DELIVERING 等非 PENDING/ACCEPTED 状态不会被自动取消 |
| `CreditScoreIntegrationTest` | `manualCancelShouldDeductCreditAndHallShouldExposePublisherCreditScore` | 发布方取消 ACCEPTED 扣 2 分、取消 PENDING 扣 1 分，接单跑腿员不因发布方取消被扣分；大厅返回更新后的 `publisherCreditScore` |
| `CreditScoreIntegrationTest` | `timeoutAutoCancelShouldDeductPublisherAndRunnerCredit` | PENDING 超时发布方扣 2 分；ACCEPTED 超时发布方再扣 2 分、接单跑腿员扣 5 分；重复扫描不重复扣分 |
| `CreditScoreIntegrationTest` | `runnerBelowSixtyShouldNotGrabOrders` | 跑腿员信誉分为 59 时抢单返回 403 且订单保持 PENDING；达到 60 分可正常抢单 |
| `ReviewIntegrationTest` | `publisherReviewShouldMarkOrderReviewedAndCapCreditAt100` | 发布方提交 5 星评价后订单进入 REVIEWED；5 星 +2 受 100 分上限约束（100→100）；发布方信誉分不变；写入“发布方评价完成”轨迹；评价列表仅一条 |
| `ReviewIntegrationTest` | `runnerCannotReviewPublisherAndGoodReviewShouldRaiseRunnerCredit` | 跑腿员尝试评价发布方返回 403；该调用不改订单和信誉分；发布方 5 星评价使信誉分 98→100（+2）；发布方信誉分不变 |
| `ReviewIntegrationTest` | `publisherCanChooseAnonymousReview` | 发布方提交 `anonymous=true` 的 4 星评价；创建响应及列表对发布方/跑腿员均返回 anonymous=true、reviewerId=null、reviewerNickname=匿名用户、revieweeId 与评分保留；数据库 anonymous=1 且真实 reviewer_id 保留；评价后订单 REVIEWED 并退出大厅 |
| `AdminOrderStatusIntegrationTest` | `adminShouldChangeOrderStatusAndWriteTrack` | 管理员可将 PENDING 直接改为 DONE：状态/版本更新、自动补齐双方确认时间、新增 PENDING→DONE 管理员轨迹且 operatorId 为管理员；重复设置相同状态幂等；可再改 DELIVERING，不受普通状态机限制 |
| `AdminOrderStatusIntegrationTest` | `adminStatusChangeShouldValidateRoleStatusAndExistence` | 普通用户/跑腿员调用管理员改状态接口返回 403；非法/空白状态返回 400；订单不存在返回 404；订单状态不变 |
| `RunnerApplicationIntegrationTest` | `runnerRegistrationShouldRequirePhone` | 直接注册 RUNNER 未提供电话返回 400 且不落库；提供电话时注册成功，role=RUNNER、cert_status=2、phone 保存 |
| `RunnerApplicationIntegrationTest` | `phonelessUserCannotApplyAndAdminCanRejectApplication` | 无电话注册的 USER 申请、空电话申请、管理员改角色为 RUNNER 均返回 400；提交电话后申请进入待审核；管理员 `pass=false` 驳回并保留电话；重新申请后 `pass=true` 通过 |
| `RunnerApplicationIntegrationTest` | `legacyPendingApplicationWithoutPhoneCannotBeApproved` | 历史遗留无电话但 cert_status=1 的申请不能通过认证（400），仍可驳回 |
| `ContactAdminIntegrationTest` | `publisherAndRunnerCanContactAdminAndReadReply` | 发布方、接单方可就订单提交留言；非参与方 403；空内容/超长/不存在订单校验；管理员分页查看、按状态筛选、回复；留言人只能查看自己的留言及回复；管理员信息/时间/状态正确写入 |
| `ContactAdminIntegrationTest` | `contactEndpointsShouldEnforceRoles` | 普通用户不能访问管理员联系消息接口或回复；管理员不能调用面向 USER/RUNNER 的留言接口；未登录访问 401 |
| `OpenApiIntegrationTest` | `openApiShouldDocumentAllApisWithMetadataAndJwtSecurity` | `/v3/api-docs` 返回 OpenAPI 3.1；36 个业务接口的 `operationId`、summary、description、tag 完整；受保护接口标注 BearerAuth、注册/登录/滑动验证码为公开；统一响应 schema 含 code/message/data；上传接口 file 为 binary；内部 `@RequestAttribute` 不出现在参数中 |
| `OpenApiIntegrationTest` | `documentationUisShouldBeAccessibleWithoutToken` | 未携带 token 时 `/doc.html`（Knife4j）、`/swagger-ui/index.html`（Swagger UI）和 `/v3/api-docs/swagger-config` 均可访问；Knife4j 页面引用的 WebJar 静态资源可读取 |

并发测试使用 `CountDownLatch` 让两个线程同时发起 MockMvc 抢单请求，通过订单表的 `version`
乐观锁和条件更新保证只有一个成功，避免以顺序调用冒充并发。

### 2.3 运行方式

```bash
cd backend
mvn test
```

仅运行新增集成测试：

```bash
mvn -Dtest=AuthIntegrationTest,CaptchaIntegrationTest,AccountDeletionIntegrationTest,OrderIntegrationTest,ReviewIntegrationTest,UploadIntegrationTest,OrderTimeoutIntegrationTest,CreditScoreIntegrationTest,AdminOrderStatusIntegrationTest,RunnerApplicationIntegrationTest,ContactAdminIntegrationTest,OpenApiIntegrationTest test
```

当前 `mvn test` 已运行完整测试套件并全部通过（72/72）。

## 3. 功能/手工测试用例表（2026-12-15 历史接口回归）

> 说明：本节是 2026-12-15 的历史真实 MySQL 接口回归记录，保留作追溯。2026-12-20 起送达确认、评价和信誉分规则已变更（双方确认送达、仅发布方评价跑腿员、信誉分 0～100 且低于 60 停止接单），表中涉及这些规则的旧断言不再代表当前版本行为；当前行为以第 2 节自动化测试和 README 为准。

### 3.1 执行说明

- 测试环境：临时 MySQL 8，执行 `sql/init.sql` 后启动后端 JAR；测试账号和订单由接口回归脚本创建。
- 种子账号：admin/admin123（ADMIN）、student/student123（USER）、runner01/runner123（RUNNER，cert=2）。
- 接口回归还创建了 manual_user、manual_runner2、manual_student2、manual_applicant 等测试账号。
- 下表“实际结果”为本轮真实 MySQL 接口回归记录；“是否通过”不以预期代替实际结果。
  `TC-BOUND-06`、`TC-BOUND-07`、`TC-PERM-08` 为已确认缺陷，分别登记为 BUG-01、BUG-02、BUG-03。
- 编号前缀含义：`NORM` 正常流程、`EXC` 异常流程、`BOUND` 边界、`PERM` 权限越权、`CONC` 并发抢单。
- 覆盖数量：正常流程 14 条、异常流程 8 条、边界 8 条、权限越权 8 条、并发抢单 1 条，共 39 条。

### 3.2 用例结果

| 用例编号 | 模块 | 前置条件 | 操作步骤 | 预期结果 | 实际结果 | 是否通过 |
| --- | --- | --- | --- | --- | --- | --- |
| TC-NORM-01 | 用户注册 | 管理员/学生/跑腿员种子账号已初始化；manual_user 不存在 | POST `/api/user/register`，username=manual_user、password=manual123；随后用该账号登录并调用 `/api/user/info` | HTTP 200、code=200；role=USER、certStatus=0；登录和查询本人信息成功；数据库密码为 BCrypt 密文（JUnit 断言） | 注册返回 HTTP 200/code=200，role=USER、certStatus=0；登录成功，`/api/user/info` 返回 200；BCrypt 密文由 JUnit 验证 | 是 |
| TC-NORM-02 | 用户登录 | student 已存在 | POST `/api/user/login`，student/student123；携带返回的 token 调用 `/api/user/info` | HTTP 200、code=200；tokenType=Bearer；token 可访问受保护接口 | 登录返回 token（Bearer）；`/api/user/info` 返回 200，userId=2 | 是 |
| TC-NORM-03 | 订单发布 | student 已登录；任务类型 id=1 存在 | POST `/api/order`，任务类型 1、赏金 15.50、期望时间为未来时间，填写取送地址/联系方式 | HTTP 200；status=PENDING；publisherId=student；初始轨迹“创建” | 发布成功，订单 ID=1，status=PENDING，初始轨迹=创建 | 是 |
| TC-NORM-04 | 订单大厅 | 订单 1 为 PENDING；runner01 已登录 | GET `/api/order/hall?task_type_id=1&sortBy=reward&sortOrder=desc&pageNum=1&pageSize=10` | HTTP 200；结果包含订单 1；摘要不含 contact、remark | 返回 200，包含订单 1，共 1 条；摘要不含 contact/remark | 是 |
| TC-NORM-05 | 抢单 | 订单 1 仍为 PENDING；runner01 已登录 | PUT `/api/order/1/grab` | HTTP 200；status=ACCEPTED；runnerId=runner01；version=1 | 抢单成功，status=ACCEPTED，runnerId=3，version=1 | 是 |
| TC-NORM-06 | 开始配送 | 订单 1 已被 runner01 接单 | PUT `/api/order/1/deliver` | HTTP 200；status=DELIVERING | 返回 200，status=DELIVERING | 是 |
| TC-NORM-07 | 确认完成 | 订单 1 为 DELIVERING；发布方 student 已登录 | PUT `/api/order/1/confirm` | HTTP 200；status=DONE | 返回 200，status=DONE | 是 |
| TC-NORM-08 | 双向评价 | 订单 1 已 DONE；student 与 runner01 初始信誉分均为 100 | student 提交 score=5 评价；runner01 提交 score=1 评价；读取双方用户信息和订单详情 | 两条评价角色分别为 USER_TO_RUNNER/RUNNER_TO_USER；runner01 信誉分 102、student 信誉分 98；订单最终 REVIEWED | 发布方 5 星（runner01 100→102），接单方 1 星（student 100→98）；订单最终 status=REVIEWED | 是 |
| TC-NORM-09 | 取消 PENDING 订单 | student 已登录；新建 PENDING 订单 | PUT 该订单 `/cancel`，不传 reason | HTTP 200；status=CANCELLED | PENDING 订单取消成功，无 reason 可提交，status=CANCELLED | 是 |
| TC-NORM-10 | 取消 ACCEPTED 订单 | student 发布订单；runner01 已抢单 | PUT 该订单 `/cancel`，请求体 `{"reason":"临时有事"}` | HTTP 200；status=CANCELLED；轨迹包含取消原因 | ACCEPTED 订单带 reason 取消成功，status=CANCELLED，轨迹包含“临时有事” | 是 |
| TC-NORM-11 | 跑腿员审核 | manual_applicant 已注册并提交认证申请；admin 已登录 | 管理员查询待审核列表；PUT `/api/admin/runner/{id}/cert`，pass=true | 待审核列表包含申请人；审核后 role=RUNNER、certStatus=2 | 待审核列表包含 applicant=true；审核通过后 role=RUNNER、certStatus=2 | 是 |
| TC-NORM-12 | 管理员用户管理 | admin 已登录；测试账号已创建 | GET `/api/admin/user/list?role=ADMIN&username=admin&pageNum=1&pageSize=10` | HTTP 200；只返回 admin；响应不包含 password | 返回 total=1，用户 admin，未返回 password 字段 | 是 |
| TC-NORM-13 | 管理员订单总览 | 订单 1 已 REVIEWED；admin 已登录 | GET `/api/admin/order/list?status=REVIEWED&pageNum=1&pageSize=50` | HTTP 200；包含订单 1，状态过滤生效 | total=1，包含订单 1 | 是 |
| TC-NORM-14 | 数据统计 | admin 已登录；已有订单、认证跑腿员等数据 | 依次 GET `/api/admin/stats/overview`、`/task-type-dist`、`/daily-orders?days=7`、`/runner-rank?limit=10` | 四个接口均 HTTP 200/code=200；统计字段齐全；任务类型 6 行、每日数据 7 行、排行至少 1 行 | 四个接口均返回 200；userCount=7，runnerCount=3，totalOrderCount=3，task-type-dist=6 行，daily-orders=7 行，runner-rank=1 行 | 是 |
| TC-EXC-01 | 重复注册 | manual_user 已存在 | POST `/api/user/register`，再次使用 username=manual_user | HTTP 409、code=409、message=用户名已存在 | 返回 HTTP 409，code=409，message=用户名已存在 | 是 |
| TC-EXC-02 | 登录异常 | student 已存在 | POST `/api/user/login`，student/wrong-password | HTTP 401、code=401、message=用户名或密码错误 | 返回 HTTP 401，code=401，message=用户名或密码错误 | 是 |
| TC-EXC-03 | 认证异常 | 已获得受保护接口访问路径 | GET `/api/user/info`，携带非法 token `invalid.token.value` | HTTP 401、code=401、message=无效的 token | 返回 HTTP 401，code=401，message=无效的 token | 是 |
| TC-EXC-04 | 订单状态流转 | 存在 student 发布的 PENDING 订单 | PUT 该订单 `/confirm` | HTTP 409、code=409、message=当前订单状态不允许确认完成 | 返回 HTTP 409，code=409，message=当前订单状态不允许确认完成 | 是 |
| TC-EXC-05 | 取消缺少原因 | 存在 ACCEPTED 订单 | PUT 该订单 `/cancel`，不传 reason | HTTP 400、code=400、message 含“必须填写取消说明”；订单仍为 ACCEPTED | 返回 HTTP 400，message=已接单的订单取消时必须填写取消说明；订单仍为 ACCEPTED | 是 |
| TC-EXC-06 | 重复评价 | 订单 6 已 DONE；student 已评价，runner01 尚未评价 | student 对订单 6 再次 POST `/api/review` | HTTP 409、code=409、message 含“您已评价过该订单” | 返回 HTTP 409，message=您已评价过该订单，不能重复评价 | 是 |
| TC-EXC-07 | 注册角色异常 | 系统已初始化 | POST `/api/user/register`，请求 role=ADMIN | HTTP 400、code=400、message 说明仅允许 USER 或 RUNNER | 返回 HTTP 400，message=role 仅允许 USER 或 RUNNER，禁止注册 ADMIN | 是 |
| TC-EXC-08 | 订单不存在 | student 已登录 | GET `/api/order/999999999` | HTTP 404、code=404、message=订单不存在 | 返回 HTTP 404，code=404，message=订单不存在 | 是 |
| TC-BOUND-01 | 赏金下限 | student 已登录 | POST `/api/order`，reward=0，其余字段合法 | HTTP 400、code=400、message=赏金必须大于 0 | 返回 HTTP 400，message=赏金必须大于 0 | 是 |
| TC-BOUND-02 | 赏金小数位 | student 已登录 | POST `/api/order`，reward=1.234，其余字段合法 | HTTP 400、code=400、message=赏金最多保留两位小数 | 返回 HTTP 400，message=赏金最多保留两位小数 | 是 |
| TC-BOUND-03 | 期望时间 | student 已登录 | POST `/api/order`，expect_time=2020-01-01 00:00:00，其余字段合法 | HTTP 400、code=400、message=期望完成时间必须晚于当前时间 | 返回 HTTP 400，message=期望完成时间必须晚于当前时间 | 是 |
| TC-BOUND-04 | 分页上限 | runner01 已登录 | GET `/api/order/hall?pageNum=1&pageSize=101` | HTTP 400、code=400、message=pageSize 必须在 1 到 100 之间 | 返回 HTTP 400，message=pageSize 必须在 1 到 100 之间 | 是 |
| TC-BOUND-05 | 评分上限 | 订单 6 已 DONE；runner01 是订单参与方且尚未评价 | runner01 POST `/api/review`，score=6 | HTTP 400、code=400、message=评分必须在 1 到 5 之间 | 返回 HTTP 400，message=评分必须在 1 到 5 之间 | 是 |
| TC-BOUND-06 | 密码最小长度 | 系统已初始化；前端注册表单要求至少 6 位密码 | POST `/api/user/register`，password=1，其余字段合法 | HTTP 400、code=400，密码长度不符合要求 | HTTP 200、code=200，message=操作成功；后端未拦截 | 否（BUG-02） |
| TC-BOUND-07 | 统计参数类型 | admin 已登录 | GET `/api/admin/stats/daily-orders?days=abc` | HTTP 400、code=400，参数格式错误 | HTTP 500、code=500，message=服务器内部错误 | 否（BUG-03） |
| TC-BOUND-08 | 统计参数范围 | admin 已登录 | GET `/api/admin/stats/daily-orders?days=31` | HTTP 400、code=400、message=days 必须在 1 到 30 之间 | 返回 HTTP 400，message=days 必须在 1 到 30 之间 | 是 |
| TC-PERM-01 | 未登录访问 | 系统已启动 | GET `/api/user/info`，不携带 Authorization | HTTP 401、code=401、message=未登录或 token 缺失 | 返回 HTTP 401，code=401，message=未登录或 token 缺失 | 是 |
| TC-PERM-02 | 普通用户越权 | student 已登录（role=USER） | GET `/api/admin/user/list` | HTTP 403、code=403、message=没有操作权限 | 返回 HTTP 403，code=403，message=没有操作权限 | 是 |
| TC-PERM-03 | 非发布者取消 | student 发布的 PENDING 订单；manual_student2 已登录 | manual_student2 PUT 该订单 `/cancel` | HTTP 403、code=403、message=只能操作自己发布的订单；订单仍为 PENDING | 返回 HTTP 403，message=只能操作自己发布的订单；订单状态仍为 PENDING | 是 |
| TC-PERM-04 | 非发布者确认 | student 的订单由 runner01 配送中（DELIVERING）；manual_student2 已登录 | manual_student2 PUT 该订单 `/confirm` | HTTP 403、code=403、message=只能由发布者确认完成；订单仍为 DELIVERING | 返回 HTTP 403，message=只能由发布者确认完成；订单仍为 DELIVERING | 是 |
| TC-PERM-05 | 非当前跑腿员配送 | student 的订单已被 runner01 抢单（ACCEPTED）；manual_runner2 已登录 | manual_runner2 PUT 该订单 `/deliver` | HTTP 403、code=403、message=只能操作自己接的订单；订单仍为 ACCEPTED | 返回 HTTP 403，message=只能操作自己接的订单；订单仍为 ACCEPTED | 是 |
| TC-PERM-06 | 非参与者评价 | 订单 6 已 DONE；manual_runner2 非参与者 | manual_runner2 POST `/api/review`，order_id=6 | HTTP 403、code=403、message=仅订单参与者可以评价 | 返回 HTTP 403，message=仅订单参与者可以评价 | 是 |
| TC-PERM-07 | 管理员自我禁用 | admin 已登录 | PUT `/api/admin/user/{adminId}/status`，status=0 | HTTP 400、code=400、message=不能禁用当前登录管理员 | 返回 HTTP 400，message=不能禁用当前登录管理员 | 是 |
| TC-PERM-08 | 降级后的旧管理员 token | manual_student2 先被提升为 ADMIN 并登录获得 ADMIN token，随后被降回 USER | 使用降级前签发的 ADMIN token 访问 GET `/api/admin/user/list` | 角色已降级，旧 token 不应再通过管理员接口校验；预期 HTTP 403 | 访问返回 HTTP 200、code=200、message=操作成功，仍可访问管理端 | 否（BUG-01） |
| TC-CONC-01 | 并发抢单 | student 发布 PENDING 订单；runner01 与 manual_runner2 均持有 RUNNER token | 两个线程并发 PUT 同一订单 `/grab`，读取订单详情 | 仅一个请求 HTTP 200，另一个 HTTP 409、message=手慢了已被抢；订单 ACCEPTED、version=1、轨迹 2 条且 runnerId 与成功请求一致 | HTTP 状态码为 200/409；成功方 runnerId=5，失败方 message=手慢了已被抢；订单 ACCEPTED、version=1、tracks=2 | 是 |

## 4. 潜在 bug 清单及修复建议

| 编号 | 严重级别 | 问题与影响 | 证据 | 修复建议 |
| --- | --- | --- | --- | --- |
| BUG-01 | 高 | JWT 中的 `role` 与账号状态在重新登录前一直有效；管理员被降级、禁用后，旧 token 仍可调用管理端接口。当前 `JwtInterceptor` 只解析 token、不查询数据库中的最新用户状态。 | TC-PERM-08 实测；`JwtInterceptor` 直接使用 JWT 中的 role 做 `@RequireRole` 校验。README 也注明当前 JWT 角色在重新登录后生效。 | 在拦截器中按 userId 查询 `sys_user`，校验 `status=1` 并以数据库中的最新 role 做权限判断；或者在用户表增加 `token_version`/令牌黑名单，角色/状态变更时使旧 token 失效，同时缩短过期时间。 |
| BUG-02 | 中 | 后端未校验密码最小长度；前端注册/修改资料要求至少 6 位，但直接调用注册接口可提交 1 位密码。 | TC-BOUND-06 实测：password=1 注册返回 200；`UserServiceImpl` 仅校验密码非空。 | 在 `RegisterRequest`、`ProfileUpdateRequest` 以及注册/修改密码服务中统一做服务端校验（例如 6–32 位），错误返回 HTTP 400/code=400；补充边界测试。 |
| BUG-03 | 中 | 非法类型的查询参数落入通用异常处理，返回 HTTP 500 而非 400；虽然响应仍为统一结构，但状态码和错误语义不符合接口规范。 | TC-BOUND-07 实测 `days=abc` 返回 HTTP 500、code=500；`GlobalExceptionHandler` 当前只处理业务异常、请求体解析、方法不支持等，未覆盖类型转换异常。 | 为 `MethodArgumentTypeMismatchException`、`MissingServletRequestParameterException` 等绑定异常增加处理器，统一返回 400 和明确 message；补充参数异常测试。 |
| BUG-04 | 高（需业务确认） | 公开注册接口允许传入 `role=RUNNER`，注册后直接得到 `cert_status=2`，绕过跑腿员申请和管理员审核流程。 | 本轮设置测试跑腿员时，`POST /api/user/register` 传 role=RUNNER 成功，返回 certStatus=2；`UserServiceImpl` 的注册角色归一化逻辑明确接受 USER/RUNNER。 | 若认证审核是强制流程，应让自助注册只允许 USER；RUNNER 必须通过 `POST /api/user/runner/apply` 并由管理员 `PUT /api/admin/runner/{id}/cert` 通过后再获得抢单资格。如果保留直注册跑腿员，应明确记录为业务约定，并评估抢单风险。 |
| BUG-05 | 低 | 订单号由“时间戳 + 4 位随机数”生成，数据库有唯一约束但发布订单时没有冲突重试；极端并发下可能因唯一键冲突返回 500。 | `OrderServiceImpl.generateOrderNo()`；订单号生成后直接用于插入。 | 使用 UUID/雪花 ID，或在 `DuplicateKeyException` 时重新生成订单号并重试（设置有限重试次数）。 |
| BUG-06 | 低 | 管理员用户名模糊查询未转义 LIKE 通配符，关键字含 `%` 或 `_` 时会扩大匹配范围，搜索结果可能不符合用户预期。 | `SysUserMapper.xml` 中 `username LIKE CONCAT('%', #{username}, '%')`。 | 对关键字中的 `%`、`_` 和转义字符进行转义，并在 SQL 中指定 `ESCAPE`；增加含通配符关键字的搜索用例。 |
| BUG-07 | 中（部署安全） | `application.yml` 内置开发用 JWT 密钥和数据库 root 密码。若生产环境未覆盖配置，可能导致 JWT 被伪造或数据库凭据泄露。 | `application.yml` 中 JWT secret 使用带“change-me”提示的默认值，数据源密码默认为 root 的固定值。 | 删除生产默认值，改为环境变量或外部密钥管理；启动时校验必须显式提供密钥；README 增加部署安全说明。 |
| BUG-08 | 低（隐私边界） | `GET /api/review/order/{id}` 仅要求登录，任意已登录用户只要知道订单 ID 即可读取该订单评价；订单详情本身只允许参与者与管理员查看。 | `ReviewController` 的评价查询方法没有订单可见性校验，也没有复用订单详情权限判断。 | 按业务规则决定：若评价仅订单参与方和管理员可见，应在查询前复用订单详情的可见性校验；若评价公开，应在接口文档中明确该策略。 |

其中 BUG-01、BUG-02、BUG-03 已由本轮接口回归直接复现；BUG-04 在本轮测试数据准备时复现；
BUG-05 至 BUG-08 为代码审查发现的潜在问题，建议后续迭代配合自动化测试修复。
