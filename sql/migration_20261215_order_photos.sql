-- ============================================================================
-- 已有数据库升级脚本：为订单增加快递单照片、送达照片字段
-- 适用于已在旧版 sql/init.sql 基础上运行过、希望保留现有数据的数据库。
-- 如果是全新安装，直接执行 sql/init.sql 即可；本脚本只需执行一次。
-- ============================================================================

USE campus_runner;

ALTER TABLE `order_task`
    ADD COLUMN `waybill_photo` VARCHAR(255) DEFAULT NULL COMMENT '快递单/取件凭证照片 URL，来自图片上传接口' AFTER `contact`,
    ADD COLUMN `delivery_photo` VARCHAR(255) DEFAULT NULL COMMENT '送达照片 URL，来自图片上传接口' AFTER `waybill_photo`;
