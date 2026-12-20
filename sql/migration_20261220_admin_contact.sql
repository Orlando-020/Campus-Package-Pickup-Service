-- ============================================================================
-- 已有数据库升级脚本：发布方/接单方联系管理员
-- 适用于已在旧版 sql/init.sql 基础上运行过、希望保留现有数据的数据库。
-- 变更内容：新增 contact_message 表（留言、管理员回复与处理状态）。
-- 全新安装直接执行 sql/init.sql，无需执行本脚本；本脚本只需执行一次。
-- ============================================================================

USE campus_runner;

CREATE TABLE IF NOT EXISTS `contact_message` (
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
