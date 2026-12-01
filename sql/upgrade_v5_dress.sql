-- ============================================================
-- v5 宠物装扮与小屋摆件增量脚本
-- 执行：mysql -u root -p --default-character-set=utf8mb4 petdiary -e "source sql/upgrade_v5_dress.sql"
-- ============================================================

ALTER TABLE pet
    ADD COLUMN accessory VARCHAR(20) NOT NULL DEFAULT 'none' COMMENT 'none/bow/beret/straw/glasses/wreath/star' AFTER room_theme,
    ADD COLUMN collar_color VARCHAR(20) NOT NULL DEFAULT 'peach' COMMENT 'peach/mint/sky/butter/lavender/red' AFTER accessory,
    ADD COLUMN room_props VARCHAR(60) NOT NULL DEFAULT '' COMMENT '逗号分隔：ball,yarn,frame,garland' AFTER collar_color;

UPDATE pet SET accessory = 'bow', collar_color = 'mint', room_props = 'ball,frame' WHERE nickname = '星星';
UPDATE pet SET accessory = 'none', collar_color = 'peach', room_props = 'ball' WHERE nickname = '毛毛';
UPDATE pet SET accessory = 'star', collar_color = 'lavender', room_props = 'garland' WHERE nickname = '团子';
