-- ============================================================================
-- 已有数据库升级脚本：账户注销改为物理删除
-- 适用于执行过 migration_20261220_account_security.sql（存在 deleted/deleted_at）
-- 且已执行 migration_20261220_admin_contact.sql 的数据库。
-- 变更内容：
--   1. 清理旧版“逻辑注销 + 匿名化”留下的已注销账号及其订单/评价/联系消息/轨迹关联；
--   2. 移除 sys_user 的 deleted、deleted_at 字段及 deleted 的 CHECK 约束。
-- 全新安装直接执行 sql/init.sql，无需执行本脚本；本脚本只需执行一次。
-- ============================================================================

USE campus_runner;

-- 先用临时表记录旧版逻辑注销账号，避免在清理过程中反复查询 sys_user。
CREATE TEMPORARY TABLE tmp_hard_delete_users (id BIGINT PRIMARY KEY);
INSERT IGNORE INTO tmp_hard_delete_users (id)
SELECT id FROM sys_user WHERE deleted = 1;

-- 删除这些账号参与的全部订单（订单轨迹、评价、订单联系消息由外键级联删除）。
DELETE ot FROM order_task ot
JOIN tmp_hard_delete_users u
  ON ot.publisher_id = u.id
  OR ot.runner_id = u.id;

-- 清理这些账号的一般联系消息、其作为评价人/被评价人的评价，以及其在其他订单轨迹上的操作人引用。
DELETE cm FROM contact_message cm
JOIN tmp_hard_delete_users u ON cm.user_id = u.id;
DELETE r FROM review r
JOIN tmp_hard_delete_users u
  ON r.reviewer_id = u.id
  OR r.reviewee_id = u.id;
UPDATE order_track ot
JOIN tmp_hard_delete_users u ON ot.operator_id = u.id
SET ot.operator_id = NULL;

-- 最后物理删除旧版已注销账号。
DELETE su FROM sys_user su
JOIN tmp_hard_delete_users u ON su.id = u.id;
DROP TEMPORARY TABLE tmp_hard_delete_users;

-- 移除旧版逻辑注销字段与 CHECK 约束；此后注销直接 DELETE 用户行。
ALTER TABLE sys_user DROP CHECK chk_sys_user_deleted;
ALTER TABLE sys_user DROP COLUMN deleted_at;
ALTER TABLE sys_user DROP COLUMN deleted;
