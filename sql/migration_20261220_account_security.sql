-- ============================================================================
-- 已有数据库升级脚本：注册安全与注销账户
-- 适用于已在旧版 sql/init.sql 基础上运行过、希望保留现有数据的数据库。
-- 全新安装直接执行 sql/init.sql，无需执行本脚本；本脚本只需执行一次。
-- 变更内容：sys_user 增加 deleted（已注销标记）与 deleted_at（注销时间）字段。
-- 账号注销由业务层完成匿名化处理，历史订单、轨迹和评价数据仍可保留以供追溯。
-- ============================================================================

USE campus_runner;

ALTER TABLE `sys_user`
    ADD COLUMN `deleted` TINYINT NOT NULL DEFAULT 0
        COMMENT '是否已注销：0-正常，1-已注销（账号已匿名化）' AFTER `status`,
    ADD COLUMN `deleted_at` DATETIME DEFAULT NULL
        COMMENT '账号注销时间' AFTER `deleted`,
    ADD CONSTRAINT `chk_sys_user_deleted` CHECK (`deleted` IN (0, 1));
