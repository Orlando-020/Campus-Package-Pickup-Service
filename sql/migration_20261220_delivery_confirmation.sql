-- ============================================================================
-- 已有数据库升级脚本：送达需双方确认
-- 适用于已在旧版 sql/init.sql 基础上运行过、希望保留现有数据的数据库。
-- 全新安装直接执行 sql/init.sql，无需执行本脚本；本脚本只需执行一次。
-- 变更内容：
--   1. 为 order_task 增加发布方确认收货时间、跑腿员确认送达时间；
--   2. 将升级前已经是 DONE / REVIEWED 的订单视为双方已确认，回填确认时间。
--   3. 将历史版本可能产生的超过 100 的信誉分统一调整为 100。
-- 说明：本脚本不删除历史评价数据；跑腿员评价发布方的旧数据可能继续保留，
--       但当前业务层只允许发布方评价跑腿员，也不再接受新的 RUNNER_TO_USER 评价。
-- ============================================================================

USE campus_runner;

ALTER TABLE `order_task`
    ADD COLUMN `publisher_confirm_time` DATETIME DEFAULT NULL
        COMMENT '发布方确认收货时间；发布方和跑腿员都确认后才算完成' AFTER `delivery_photo`,
    ADD COLUMN `runner_confirm_time` DATETIME DEFAULT NULL
        COMMENT '接单跑腿员确认送达时间；发布方和跑腿员都确认后才算完成' AFTER `publisher_confirm_time`;

UPDATE `order_task`
SET `publisher_confirm_time` = COALESCE(`publisher_confirm_time`, `update_time`),
    `runner_confirm_time` = COALESCE(`runner_confirm_time`, `update_time`)
WHERE `status` IN ('DONE', 'REVIEWED');

UPDATE `sys_user`
SET `credit_score` = 100
WHERE `credit_score` > 100;
