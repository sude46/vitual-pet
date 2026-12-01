-- ============================================================
-- v3 成长系统增量脚本（保留现有数据）
-- 适用：已经执行过 init.sql 或 upgrade_v2_3d.sql 的数据库
-- 执行：mysql -u root -p --default-character-set=utf8mb4 petdiary < sql/upgrade_v3_growth.sql
-- ============================================================

ALTER TABLE pet
    ADD COLUMN exp INT NOT NULL DEFAULT 0 COMMENT '当前等级经验' AFTER health,
    ADD COLUMN level INT NOT NULL DEFAULT 1 COMMENT '等级' AFTER exp,
    ADD COLUMN intimacy INT NOT NULL DEFAULT 0 COMMENT '亲密度' AFTER level;

CREATE TABLE achievement (
    id          INT          NOT NULL AUTO_INCREMENT,
    code        VARCHAR(40)  NOT NULL,
    name        VARCHAR(60)  NOT NULL,
    description VARCHAR(200) NOT NULL,
    icon        VARCHAR(10)  NOT NULL DEFAULT '★',
    sort_no     INT          NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    UNIQUE KEY uk_code (code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='成就定义';

CREATE TABLE user_achievement (
    id             BIGINT   NOT NULL AUTO_INCREMENT,
    user_id        BIGINT   NOT NULL,
    achievement_id INT      NOT NULL,
    unlock_time    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_ach (user_id, achievement_id),
    KEY idx_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户成就';

INSERT INTO achievement (code, name, description, icon, sort_no) VALUES
('FIRST_HOME', '安家啦', '领养第一只宠物', '⌂', 1),
('LEVEL_5', '长大了一岁', '宠物达到 5 级', '★', 2),
('CARE_20', '细心照料', '累计记录 20 条培养日记', '✎', 3),
('JOURNAL_3', '手账作者', '累计 3 篇心得通过审核', '♡', 4),
('SPECIES_3', '毛孩子之家', '拥有 3 种不同的宠物', '✿', 5),
('INTIMACY_100', '形影不离', '任意宠物亲密度达到 100', '♛', 6);

-- 演示数据：按现有宠物补一点等级与亲密度
UPDATE pet SET exp = 20, level = 3, intimacy = 60 WHERE nickname = '星星';
UPDATE pet SET exp = 40, level = 2, intimacy = 35 WHERE nickname = '毛毛';
UPDATE pet SET exp = 10, level = 1, intimacy = 12 WHERE nickname = '团子';
