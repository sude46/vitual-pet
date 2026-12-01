-- ============================================================
-- v6 多装饰增量脚本（每只宠物最多 4 件）
-- 执行：mysql -u root -p --default-character-set=utf8mb4 petdiary -e "source sql/upgrade_v6_multi_dress.sql"
-- ============================================================

ALTER TABLE pet
    MODIFY COLUMN accessory VARCHAR(100) NOT NULL DEFAULT '' COMMENT '逗号分隔，最多 4 件';

UPDATE pet SET accessory = '' WHERE accessory = 'none';

-- 给演示宠物搭配几件，方便直接看到效果
UPDATE pet SET accessory = 'bow,glasses' WHERE nickname = '星星';
UPDATE pet SET accessory = '' WHERE nickname = '毛毛';
UPDATE pet SET accessory = 'star,scarf' WHERE nickname = '团子';
