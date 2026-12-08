-- ============================================================
-- v7：数据一致性与查询索引
-- 执行方式（在项目根目录）：
--   mysql -u petdiary -p --default-character-set=utf8mb4 petdiary -e "source sql/upgrade_v7_integrity_indexes.sql"
-- 说明：只加索引，不改数据；重复执行前请先确认索引是否已存在。
-- ============================================================

USE petdiary;

-- 排行榜：WHERE is_public=1 ORDER BY intimacy DESC, level DESC, exp DESC
ALTER TABLE pet
  ADD KEY idx_public_rank (is_public, intimacy, level, exp),
  ADD KEY idx_public_id (is_public, id);

-- 举报按目标删除/查询
ALTER TABLE report
  ADD KEY idx_target (target_type, target_id);

-- 广场公开心得与后台审核列表
ALTER TABLE owner_journal
  ADD KEY idx_public_audit (is_public, audit_status, create_time);
