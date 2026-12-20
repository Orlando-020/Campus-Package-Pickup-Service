-- ============================================================================
-- 校园跑腿代取平台（campus-runner）数据库初始化脚本
-- 适用版本：MySQL 8.0.16+（使用了 CHECK 约束，8.0.16 起 CHECK 才会真正生效）
-- 字符集：utf8mb4    存储引擎：InnoDB
--
-- 使用说明：
--   1. 本脚本会先删除并重建 6 张业务表，再写入初始数据，方便课程演示反复初始化；
--      重复执行会清空这 6 张表中已有的数据，请勿在有重要数据的库上直接执行。
--   2. 预置账号的明文密码仅用于课程演示，password 字段保存的是 BCrypt 密文，
--      部署到真实环境前必须修改密码。
--   3. 外键策略：用户、任务类型被订单引用时不允许物理删除（RESTRICT）；
--      删除订单时其轨迹、评价、订单联系消息随之删除（CASCADE）；轨迹操作人被删除时置空（SET NULL）；
--      注销账户时由服务端先删除相关订单/评价/联系消息，再物理删除用户行。
-- ============================================================================

-- 创建数据库（若不存在）并切换到该数据库
CREATE DATABASE IF NOT EXISTS campus_runner
    DEFAULT CHARSET utf8mb4
    COLLATE utf8mb4_0900_ai_ci;

USE campus_runner;

-- 保证当前连接使用 utf8mb4，避免中文种子数据和注释乱码
SET NAMES utf8mb4;

-- 按外键依赖的逆序删表：先删子表，再删父表
DROP TABLE IF EXISTS `contact_message`;
DROP TABLE IF EXISTS `review`;
DROP TABLE IF EXISTS `order_track`;
DROP TABLE IF EXISTS `order_task`;
DROP TABLE IF EXISTS `task_type`;
DROP TABLE IF EXISTS `sys_user`;

-- ============================================================================
-- 1. 用户表 sys_user
-- 普通用户、跑腿员、管理员共用一张账号表，通过 role 区分角色；
-- cert_status 单独记录跑腿员认证进度：0未认证、1待审核、2已通过、3已驳回。
-- ============================================================================
CREATE TABLE `sys_user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID，主键，自增',
    `username` VARCHAR(50) NOT NULL COMMENT '登录账号，唯一，建议使用学号或自定义账号',
    `password` VARCHAR(100) NOT NULL COMMENT '登录密码的 BCrypt 密文（BCrypt 固定60字符，预留至100字符）',
    `nickname` VARCHAR(50) NOT NULL DEFAULT '' COMMENT '用户昵称/显示名称',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    `avatar` VARCHAR(255) DEFAULT NULL COMMENT '头像地址，保存图片URL或静态资源路径',
    `role` VARCHAR(20) NOT NULL DEFAULT 'USER' COMMENT '用户角色：USER-普通用户，RUNNER-跑腿员，ADMIN-管理员',
    `cert_status` TINYINT NOT NULL DEFAULT 0 COMMENT '跑腿员认证状态：0-未认证，1-待审核，2-已通过，3-已驳回',
    `credit_score` INT NOT NULL DEFAULT 100 COMMENT '信誉分，默认100，最高100，最低0；跑腿员低于60暂停接单',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '账号状态：1-正常，0-禁用',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间，记录更新时自动刷新',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_sys_user_username` (`username`),
    KEY `idx_sys_user_role_status` (`role`, `status`),
    KEY `idx_sys_user_cert_status` (`cert_status`),
    CONSTRAINT `chk_sys_user_role` CHECK (`role` IN ('USER', 'RUNNER', 'ADMIN')),
    CONSTRAINT `chk_sys_user_cert_status` CHECK (`cert_status` IN (0, 1, 2, 3)),
    CONSTRAINT `chk_sys_user_credit_score` CHECK (`credit_score` BETWEEN 0 AND 100),
    CONSTRAINT `chk_sys_user_status` CHECK (`status` IN (0, 1))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户表：存储普通用户、跑腿员和管理员的账号、角色、认证与信用信息';

-- ============================================================================
-- 2. 任务类型表 task_type
-- 维护校园跑腿的 6 个固定任务分类，发布订单时通过 task_type_id 关联；
-- icon 保存前端图标标识，sort_order 控制前端展示顺序。
-- ============================================================================
CREATE TABLE `task_type` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '任务类型ID，主键，自增',
    `name` VARCHAR(30) NOT NULL COMMENT '任务类型名称：取快递、代买、代送文件、打印、排队、其他',
    `icon` VARCHAR(255) NOT NULL DEFAULT '' COMMENT '图标标识或图标URL，前端据此展示对应图标',
    `sort_order` INT NOT NULL DEFAULT 0 COMMENT '排序值，数值越小越靠前',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_task_type_name` (`name`),
    KEY `idx_task_type_sort_order` (`sort_order`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='任务类型表：维护取快递、代买、代送文件、打印、排队、其他等任务分类';

-- ============================================================================
-- 3. 订单主表 order_task
-- 一行代表一个跑腿订单；publisher_id 记录发布者，runner_id 记录接单跑腿员；
-- runner_id 可为 NULL，表示订单尚未被接单；version 用于接单时的乐观锁控制。
-- ============================================================================
CREATE TABLE `order_task` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '订单ID，主键，自增',
    `order_no` VARCHAR(64) NOT NULL COMMENT '订单编号，唯一，用于页面展示和业务查询',
    `task_type_id` BIGINT NOT NULL COMMENT '任务类型ID，外键关联task_type.id',
    `publisher_id` BIGINT NOT NULL COMMENT '发布者用户ID，外键关联sys_user.id',
    `runner_id` BIGINT DEFAULT NULL COMMENT '接单跑腿员用户ID，外键关联sys_user.id，未接单时为NULL',
    `reward` DECIMAL(10,2) NOT NULL COMMENT '跑腿赏金，单位元，保留两位小数',
    `pickup_addr` VARCHAR(255) NOT NULL COMMENT '取件/购买/办理地点',
    `delivery_addr` VARCHAR(255) NOT NULL COMMENT '送达地点',
    `expect_time` DATETIME NOT NULL COMMENT '期望完成时间',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注：取件码、物品信息、特殊要求等',
    `contact` VARCHAR(50) NOT NULL COMMENT '联系方式：联系人姓名、手机号或微信号',
    `waybill_photo` VARCHAR(255) DEFAULT NULL COMMENT '快递单/取件凭证照片 URL，来自图片上传接口',
    `delivery_photo` VARCHAR(255) DEFAULT NULL COMMENT '送达照片 URL，来自配送时上传的图片',
    `publisher_confirm_time` DATETIME DEFAULT NULL COMMENT '发布方确认收货时间；发布方和跑腿员都确认后才算完成',
    `runner_confirm_time` DATETIME DEFAULT NULL COMMENT '接单跑腿员确认送达时间；发布方和跑腿员都确认后才算完成',
    `status` VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT '订单状态：PENDING-待接单，ACCEPTED-已接单，DELIVERING-配送中，DONE-已完成待评价，REVIEWED-已评价，CANCELLED-已取消',
    `version` INT NOT NULL DEFAULT 0 COMMENT '乐观锁版本号，接单时通过version条件更新防止并发重复接单',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间，订单状态或内容变更时自动刷新',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_task_order_no` (`order_no`),
    KEY `idx_order_task_status` (`status`),
    KEY `idx_order_task_create_time` (`create_time`),
    KEY `idx_order_task_task_type_id` (`task_type_id`),
    KEY `idx_order_task_publisher_id` (`publisher_id`),
    KEY `idx_order_task_runner_id` (`runner_id`),
    CONSTRAINT `fk_order_task_task_type` FOREIGN KEY (`task_type_id`) REFERENCES `task_type` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT `fk_order_task_publisher` FOREIGN KEY (`publisher_id`) REFERENCES `sys_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT `fk_order_task_runner` FOREIGN KEY (`runner_id`) REFERENCES `sys_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT `chk_order_task_reward` CHECK (`reward` >= 0),
    CONSTRAINT `chk_order_task_status` CHECK (`status` IN ('PENDING', 'ACCEPTED', 'DELIVERING', 'DONE', 'REVIEWED', 'CANCELLED')),
    CONSTRAINT `chk_order_task_version` CHECK (`version` >= 0),
    CONSTRAINT `chk_order_task_runner_not_publisher` CHECK (`runner_id` IS NULL OR `runner_id` <> `publisher_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='订单主表：记录跑腿需求的发布者、接单者、赏金、地址、期望时间、凭证照片、双方确认送达时间与订单状态';

-- ============================================================================
-- 4. 订单轨迹表 order_track
-- 每次订单状态变化写入一条轨迹，形成订单进度时间线；
-- from_status 表示变更前状态（发布订单时为 NULL），to_status 表示变更后状态；
-- operator_id 记录本次操作人，定时任务等系统自动触发时可为 NULL。
-- ============================================================================
CREATE TABLE `order_track` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '轨迹ID，主键，自增',
    `order_id` BIGINT NOT NULL COMMENT '订单ID，外键关联order_task.id',
    `from_status` VARCHAR(20) DEFAULT NULL COMMENT '变更前状态，创建订单时无变更前状态，为NULL',
    `to_status` VARCHAR(20) NOT NULL COMMENT '变更后状态，取值范围与order_task.status一致',
    `operator_id` BIGINT DEFAULT NULL COMMENT '操作人用户ID，外键关联sys_user.id，系统自动记录时可为NULL',
    `description` VARCHAR(255) NOT NULL COMMENT '轨迹描述，例如发布订单、跑腿员接单、确认取件、确认完成、取消订单',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '轨迹产生时间',
    PRIMARY KEY (`id`),
    KEY `idx_order_track_order_time` (`order_id`, `create_time`),
    KEY `idx_order_track_operator_id` (`operator_id`),
    CONSTRAINT `fk_order_track_order` FOREIGN KEY (`order_id`) REFERENCES `order_task` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
    CONSTRAINT `fk_order_track_operator` FOREIGN KEY (`operator_id`) REFERENCES `sys_user` (`id`) ON DELETE SET NULL ON UPDATE RESTRICT,
    CONSTRAINT `chk_order_track_from_status` CHECK (`from_status` IS NULL OR `from_status` IN ('PENDING', 'ACCEPTED', 'DELIVERING', 'DONE', 'REVIEWED', 'CANCELLED')),
    CONSTRAINT `chk_order_track_to_status` CHECK (`to_status` IN ('PENDING', 'ACCEPTED', 'DELIVERING', 'DONE', 'REVIEWED', 'CANCELLED'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='订单轨迹表：按时间记录订单每次状态变更及操作人，用于订单进度时间线';

-- ============================================================================
-- 5. 评价表 review
-- 订单双方确认完成后，仅由发布者对接单跑腿员进行单向评价，因此一个订单最多一条 USER_TO_RUNNER 评价；
-- 不再允许跑腿员给发布方打分。唯一索引 uk_review_order_reviewer 保证同一评价人对同一订单只能评价一次。
-- ============================================================================
CREATE TABLE `review` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '评价ID，主键，自增',
    `order_id` BIGINT NOT NULL COMMENT '订单ID，外键关联order_task.id',
    `reviewer_id` BIGINT NOT NULL COMMENT '评价人用户ID，外键关联sys_user.id',
    `reviewee_id` BIGINT NOT NULL COMMENT '被评价人用户ID，外键关联sys_user.id',
    `score` TINYINT NOT NULL COMMENT '评分：1至5星，数值越高评价越好',
    `content` VARCHAR(500) DEFAULT NULL COMMENT '评价内容，可为空',
    `role_type` VARCHAR(20) NOT NULL COMMENT '评价方向：USER_TO_RUNNER-发布者评跑腿员',
    `anonymous` TINYINT NOT NULL DEFAULT 0 COMMENT '是否匿名评价：0-展示发布方昵称，1-匿名展示（隐藏评价人身份）',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '评价时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_review_order_reviewer` (`order_id`, `reviewer_id`),
    KEY `idx_review_reviewer_id` (`reviewer_id`),
    KEY `idx_review_reviewee_id` (`reviewee_id`),
    CONSTRAINT `fk_review_order` FOREIGN KEY (`order_id`) REFERENCES `order_task` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
    CONSTRAINT `fk_review_reviewer` FOREIGN KEY (`reviewer_id`) REFERENCES `sys_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT `fk_review_reviewee` FOREIGN KEY (`reviewee_id`) REFERENCES `sys_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT `chk_review_score` CHECK (`score` BETWEEN 1 AND 5),
    CONSTRAINT `chk_review_role_type` CHECK (`role_type` = 'USER_TO_RUNNER'),
    CONSTRAINT `chk_review_anonymous` CHECK (`anonymous` IN (0, 1)),
    CONSTRAINT `chk_review_not_self` CHECK (`reviewer_id` <> `reviewee_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='评价表：记录订单完成后发布者对跑腿员的单向评价';

-- ============================================================================
-- 6. 联系管理员消息表 contact_message
-- 发布方或接单方可以就自己参与的订单（order_id 可为空）向管理员留言；
-- 管理员回复后 status 变为 REPLIED，并记录 replied_by、replied_at、reply。
-- 用户注销、订单删除时消息级联删除；回复管理员被删除时仅将 replied_by 置空。
-- ============================================================================
CREATE TABLE `contact_message` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '联系消息ID，主键，自增',
    `user_id` BIGINT NOT NULL COMMENT '留言用户ID，发布方或接单跑腿员',
    `order_id` BIGINT DEFAULT NULL COMMENT '关联订单ID，可为空（一般咨询）',
    `content` VARCHAR(500) NOT NULL COMMENT '留言内容',
    `reply` VARCHAR(500) DEFAULT NULL COMMENT '管理员回复内容',
    `status` VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT '处理状态：PENDING-待回复，REPLIED-已回复',
    `replied_by` BIGINT DEFAULT NULL COMMENT '回复管理员用户ID',
    `replied_at` DATETIME DEFAULT NULL COMMENT '管理员回复时间',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '留言时间',
    PRIMARY KEY (`id`),
    KEY `idx_contact_user_id` (`user_id`),
    KEY `idx_contact_order_id` (`order_id`),
    KEY `idx_contact_status` (`status`),
    CONSTRAINT `fk_contact_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
    CONSTRAINT `fk_contact_order` FOREIGN KEY (`order_id`) REFERENCES `order_task` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
    CONSTRAINT `fk_contact_replied_by` FOREIGN KEY (`replied_by`) REFERENCES `sys_user` (`id`) ON DELETE SET NULL ON UPDATE RESTRICT,
    CONSTRAINT `chk_contact_status` CHECK (`status` IN ('PENDING', 'REPLIED'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='联系管理员消息表：发布方/接单方留言及管理员回复';

-- ============================================================================
-- 初始化数据
-- ============================================================================

-- ----------------------------------------------------------------------------
-- 预置账号：
--   admin    / admin123    ：管理员，未认证
--   student  / student123  ：普通用户，未认证
--   runner01 / runner123   ：已通过认证的跑腿员（role=RUNNER，cert_status=2）
-- password 列保存 BCrypt(cost=10) 密文，以下三条为 Spring Security BCrypt 生成结果；
-- 明文密码只写在注释中用于课程演示，真实项目上线前必须修改。
-- ----------------------------------------------------------------------------
INSERT INTO `sys_user` (`id`, `username`, `password`, `nickname`, `phone`, `avatar`, `role`, `cert_status`, `credit_score`, `status`) VALUES
(1, 'admin', '$2a$10$pPT.Ny1zocVp9/7Sq90NBuk0lL0yLFmHdLOaoNcjroybvkgGnsN8K', '平台管理员', '13800000001', NULL, 'ADMIN', 0, 100, 1), -- 明文密码：admin123
(2, 'student', '$2a$10$K.lgQTNv0O./ZT/h/ZlD5enlZ1X8lMKWif81mcO.U1IZKtcz2aTjq', '示例学生', '13800000002', NULL, 'USER', 0, 100, 1), -- 明文密码：student123
(3, 'runner01', '$2a$10$54T5H9Z4cfIYmFU6d/5lGu7NeI/se0JV98cTIOP7/U1n2r.Lg94sS', '示例跑腿员', '13800000003', NULL, 'RUNNER', 2, 100, 1); -- 明文密码：runner123

-- ----------------------------------------------------------------------------
-- 预置任务类型：6 类校园跑腿业务
-- icon 为前端图标标识（前端据此映射到 Element Plus 图标或自定义图片），
-- sort_order 越小越靠前，便于前端按顺序渲染任务分类。
-- ----------------------------------------------------------------------------
INSERT INTO `task_type` (`id`, `name`, `icon`, `sort_order`) VALUES
(1, '取快递', 'express', 1),
(2, '代买', 'shopping', 2),
(3, '代送文件', 'document', 3),
(4, '打印', 'print', 4),
(5, '排队', 'queue', 5),
(6, '其他', 'other', 6);
