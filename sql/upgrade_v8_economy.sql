-- ============================================================
-- v8：金币、商店与每日签到
-- 执行方式（在项目根目录）：
--   mysql -u petdiary -p --default-character-set=utf8mb4 petdiary -e "source sql/upgrade_v8_economy.sql"
-- 说明：新增字段带默认值，不清空已有数据；脚本只需执行一次。
-- ============================================================

USE petdiary;

ALTER TABLE `user`
  ADD COLUMN coins INT NOT NULL DEFAULT 50 COMMENT '金币余额' AFTER status;

ALTER TABLE item
  ADD COLUMN price INT NOT NULL DEFAULT 30 COMMENT '商店售价（金币）' AFTER health_delta;

CREATE TABLE IF NOT EXISTS coin_log (
  id            BIGINT       NOT NULL AUTO_INCREMENT,
  user_id       BIGINT       NOT NULL,
  delta         INT          NOT NULL COMMENT '正数收入，负数支出',
  reason        VARCHAR(20)  NOT NULL COMMENT 'CHECKIN/INTERACT/PURCHASE',
  ref_type      VARCHAR(20)  NULL,
  ref_id        BIGINT       NULL,
  balance_after INT          NOT NULL,
  create_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_user_time (user_id, create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='金币流水';

CREATE TABLE IF NOT EXISTS daily_checkin (
  id           BIGINT   NOT NULL AUTO_INCREMENT,
  user_id      BIGINT   NOT NULL,
  checkin_date DATE     NOT NULL,
  reward       INT      NOT NULL DEFAULT 10,
  create_time  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_user_date (user_id, checkin_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='每日签到';

-- 给已有道具一个演示价格（可按需调整）
UPDATE item SET price = 20 WHERE name = '香脆小鱼干';
UPDATE item SET price = 25 WHERE name = '毛线球';
UPDATE item SET price = 35 WHERE name = '营养膏';
UPDATE item SET price = 50 WHERE name = '万能药剂';
UPDATE item SET price = 15 WHERE name = '薄荷糖';
