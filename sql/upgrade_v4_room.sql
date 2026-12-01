-- ============================================================
-- v4 3D 小屋布置增量脚本
-- 执行：mysql -u root -p --default-character-set=utf8mb4 petdiary -e "source sql/upgrade_v4_room.sql"
-- ============================================================

ALTER TABLE pet
    ADD COLUMN room_theme VARCHAR(20) NOT NULL DEFAULT 'cream' COMMENT 'cream/forest/night' AFTER intimacy;

UPDATE pet SET room_theme = 'forest' WHERE nickname = '星星';
UPDATE pet SET room_theme = 'night' WHERE nickname = '团子';
