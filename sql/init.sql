-- ============================================================
-- 虚拟宠物养成与日记系统 数据库初始化脚本
-- 执行方式（在项目根目录）：
--   mysql -u root -p < sql/init.sql
-- 说明：使用独立账号 petdiary 连接业务库，避免应用直接使用 root。
-- ============================================================

CREATE DATABASE IF NOT EXISTS petdiary
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

CREATE USER IF NOT EXISTS 'petdiary'@'localhost' IDENTIFIED BY 'PetDiary@2026';
ALTER USER 'petdiary'@'localhost' IDENTIFIED BY 'PetDiary@2026';
GRANT ALL PRIVILEGES ON petdiary.* TO 'petdiary'@'localhost';
FLUSH PRIVILEGES;

USE petdiary;

-- 按外键依赖顺序清理，便于反复初始化
DROP TABLE IF EXISTS coin_log;
DROP TABLE IF EXISTS daily_checkin;
DROP TABLE IF EXISTS report;
DROP TABLE IF EXISTS handbook;
DROP TABLE IF EXISTS inner_template;
DROP TABLE IF EXISTS inner_diary;
DROP TABLE IF EXISTS owner_journal;
DROP TABLE IF EXISTS care_diary;
DROP TABLE IF EXISTS user_item;
DROP TABLE IF EXISTS item;
DROP TABLE IF EXISTS pet;
DROP TABLE IF EXISTS pet_species;
DROP TABLE IF EXISTS `user`;

-- ------------------------------------------------------------
-- 用户
-- ------------------------------------------------------------
CREATE TABLE `user` (
  id          BIGINT       NOT NULL AUTO_INCREMENT,
  username    VARCHAR(50)  NOT NULL COMMENT '登录名',
  password    VARCHAR(128) NOT NULL COMMENT 'BCrypt；兼容旧版 盐$SHA-256',
  nickname    VARCHAR(50)  NOT NULL,
  role        VARCHAR(10)  NOT NULL DEFAULT 'USER' COMMENT 'USER/ADMIN',
  status      TINYINT      NOT NULL DEFAULT 1 COMMENT '1正常 0禁用',
  coins       INT          NOT NULL DEFAULT 50 COMMENT '金币余额',
  create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户';

-- ------------------------------------------------------------
-- 宠物种类
-- ------------------------------------------------------------
CREATE TABLE pet_species (
  id          BIGINT       NOT NULL AUTO_INCREMENT,
  name        VARCHAR(50)  NOT NULL,
  model_key   VARCHAR(30)  NOT NULL DEFAULT 'cat',
  description VARCHAR(500) NOT NULL DEFAULT '',
  init_hunger INT          NOT NULL DEFAULT 80,
  init_mood   INT          NOT NULL DEFAULT 80,
  init_health INT          NOT NULL DEFAULT 80,
  image_path  VARCHAR(255) NOT NULL DEFAULT '',
  enabled     TINYINT      NOT NULL DEFAULT 1,
  create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='宠物种类';

-- ------------------------------------------------------------
-- 宠物
-- ------------------------------------------------------------
CREATE TABLE pet (
  id                 BIGINT      NOT NULL AUTO_INCREMENT,
  owner_id           BIGINT      NOT NULL,
  species_id         BIGINT      NOT NULL,
  nickname           VARCHAR(50) NOT NULL,
  hunger             INT         NOT NULL DEFAULT 80,
  mood               INT         NOT NULL DEFAULT 80,
  health             INT         NOT NULL DEFAULT 80,
  exp                INT         NOT NULL DEFAULT 0 COMMENT '当前等级经验',
  level              INT         NOT NULL DEFAULT 1 COMMENT '等级',
  intimacy           INT         NOT NULL DEFAULT 0 COMMENT '亲密度',
  room_theme         VARCHAR(20) NOT NULL DEFAULT 'cream' COMMENT 'cream/forest/night',
  accessory          VARCHAR(100) NOT NULL DEFAULT '' COMMENT '逗号分隔，最多 4 件：bow/beret/...',
  collar_color       VARCHAR(20) NOT NULL DEFAULT 'peach' COMMENT 'peach/mint/sky/butter/lavender/red',
  room_props         VARCHAR(60) NOT NULL DEFAULT '' COMMENT '逗号分隔：ball,yarn,frame,garland',
  status             VARCHAR(20) NOT NULL DEFAULT 'NORMAL' COMMENT 'NORMAL/HUNGRY/LOW/WEAK',
  last_interact_time DATETIME    NULL,
  last_settle_time   DATETIME    NULL,
  create_time        DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  is_public          TINYINT     NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  KEY idx_owner (owner_id),
  KEY idx_public_rank (is_public, intimacy, level, exp),
  KEY idx_public_id (is_public, id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='宠物';

-- ------------------------------------------------------------
-- 道具
-- ------------------------------------------------------------
CREATE TABLE item (
  id           BIGINT       NOT NULL AUTO_INCREMENT,
  name         VARCHAR(50)  NOT NULL,
  description  VARCHAR(500) NOT NULL DEFAULT '',
  hunger_delta INT          NOT NULL DEFAULT 0 COMMENT '饥饿值变化',
  mood_delta   INT          NOT NULL DEFAULT 0 COMMENT '心情值变化',
  health_delta INT          NOT NULL DEFAULT 0 COMMENT '健康值变化',
  price        INT          NOT NULL DEFAULT 30 COMMENT '商店售价（金币）',
  image_path   VARCHAR(255) NOT NULL DEFAULT '',
  on_shelf     TINYINT      NOT NULL DEFAULT 1 COMMENT '是否上架',
  create_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='道具';

-- ------------------------------------------------------------
-- 用户道具背包
-- ------------------------------------------------------------
CREATE TABLE user_item (
  id      BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  item_id BIGINT NOT NULL,
  quantity INT   NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  UNIQUE KEY uk_user_item (user_id, item_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户道具';

-- ------------------------------------------------------------
-- 培养日记（系统自动记录）
-- ------------------------------------------------------------
CREATE TABLE care_diary (
  id             BIGINT       NOT NULL AUTO_INCREMENT,
  pet_id         BIGINT       NOT NULL,
  user_id        BIGINT       NOT NULL,
  action_type    VARCHAR(20)  NOT NULL COMMENT 'ADOPT/FEED/PLAY/ITEM/SYSTEM',
  item_id        BIGINT       NULL,
  change_summary VARCHAR(255) NOT NULL DEFAULT '',
  remark         VARCHAR(255) NULL COMMENT '用户补写备注',
  create_time    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_pet_time (pet_id, create_time),
  KEY idx_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='培养日记';

-- ------------------------------------------------------------
-- 主人心得
-- ------------------------------------------------------------
CREATE TABLE owner_journal (
  id            BIGINT       NOT NULL AUTO_INCREMENT,
  user_id       BIGINT       NOT NULL,
  pet_id        BIGINT       NOT NULL,
  title         VARCHAR(100) NOT NULL,
  content       TEXT         NOT NULL,
  is_public     TINYINT      NOT NULL DEFAULT 0,
  audit_status  VARCHAR(20)  NOT NULL DEFAULT 'PRIVATE' COMMENT 'PRIVATE/PENDING/APPROVED/REJECTED',
  reject_reason VARCHAR(255) NULL,
  create_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_user (user_id),
  KEY idx_audit (audit_status),
  KEY idx_pet (pet_id),
  KEY idx_public_audit (is_public, audit_status, create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='主人心得';

-- ------------------------------------------------------------
-- 宠物内心日记（只读，系统生成）
-- ------------------------------------------------------------
CREATE TABLE inner_diary (
  id          BIGINT       NOT NULL AUTO_INCREMENT,
  pet_id      BIGINT       NOT NULL,
  rule_tag    VARCHAR(30)  NOT NULL COMMENT 'HUNGRY/FED/HAPPY/MISS/ITEM/WEAK/NORMAL/PLAY',
  content     VARCHAR(500) NOT NULL,
  create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_pet_time (pet_id, create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='内心日记';

-- ------------------------------------------------------------
-- 内心日记模板库
-- ------------------------------------------------------------
CREATE TABLE inner_template (
  id          BIGINT       NOT NULL AUTO_INCREMENT,
  rule_tag    VARCHAR(30)  NOT NULL,
  content     VARCHAR(500) NOT NULL,
  enabled     TINYINT      NOT NULL DEFAULT 1,
  create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_tag (rule_tag)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='内心日记模板';

-- ------------------------------------------------------------
-- 图鉴
-- ------------------------------------------------------------
CREATE TABLE handbook (
  id         BIGINT       NOT NULL AUTO_INCREMENT,
  user_id    BIGINT       NOT NULL,
  hand_type  VARCHAR(20)  NOT NULL COMMENT 'SPECIES/ITEM/STATUS',
  ref_key    VARCHAR(100) NOT NULL,
  first_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_user_type_key (user_id, hand_type, ref_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='图鉴';

-- ------------------------------------------------------------
-- 举报
-- ------------------------------------------------------------
CREATE TABLE report (
  id           BIGINT       NOT NULL AUTO_INCREMENT,
  reporter_id  BIGINT       NOT NULL,
  target_type  VARCHAR(20)  NOT NULL COMMENT 'JOURNAL/PET',
  target_id    BIGINT       NOT NULL,
  reason       VARCHAR(255) NOT NULL,
  status       VARCHAR(20)  NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/HANDLED',
  admin_note   VARCHAR(255) NULL,
  create_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  handle_time  DATETIME     NULL,
  PRIMARY KEY (id),
  KEY idx_status (status),
  KEY idx_target (target_type, target_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='举报';

-- ------------------------------------------------------------
-- 成就定义
-- ------------------------------------------------------------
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

-- ------------------------------------------------------------
-- 用户成就
-- ------------------------------------------------------------
CREATE TABLE user_achievement (
  id             BIGINT   NOT NULL AUTO_INCREMENT,
  user_id        BIGINT   NOT NULL,
  achievement_id INT      NOT NULL,
  unlock_time    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_user_ach (user_id, achievement_id),
  KEY idx_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户成就';

-- ------------------------------------------------------------
-- 金币流水
-- ------------------------------------------------------------
CREATE TABLE coin_log (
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

-- ------------------------------------------------------------
-- 每日签到
-- ------------------------------------------------------------
CREATE TABLE daily_checkin (
  id           BIGINT   NOT NULL AUTO_INCREMENT,
  user_id      BIGINT   NOT NULL,
  checkin_date DATE     NOT NULL,
  reward       INT      NOT NULL DEFAULT 10,
  create_time  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_user_date (user_id, checkin_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='每日签到';

-- ============================================================
-- 初始化数据
-- ============================================================

-- 管理员：admin / 123456
-- 演示用户：alice / 123456，bob / 123456
INSERT INTO `user` (username, password, nickname, role, status) VALUES
('admin', '2d8d1914318d987c28f4126c32331bd2$726de301b3b6809999f1aab397a24a9bd2e943c6ee1e89c5a866645d6ae60db1', '系统管理员', 'ADMIN', 1),
('alice', '9a8b7c6d5e4f3a2b1c0d9e8f7a6b5c4d$7f52086ed0b801a188e6e9f73eb6c7f0df61c1f6b8381f7a5646173b76df012d', '小艾', 'USER', 1),
('bob',   '1a2b3c4d5e6f7a8b9c0d1e2f3a4b5c6d$f51f91bc566e602f38351626c33bba62c4ca633052b1b3c4c2518657fcfba6a0', '小博', 'USER', 1);

-- 宠物种类
INSERT INTO pet_species (name, model_key, description, init_hunger, init_mood, init_health, image_path, enabled) VALUES
('星尘猫', 'cat', '爱看星星的小猫，性格安静，被抚摸时会发出呼噜声。', 80, 80, 80, 'static/img/species-cat.svg', 1),
('云朵犬', 'dog', '像一团会走路的云，精力旺盛，最喜欢的运动是追着自己的尾巴。', 70, 85, 80, 'static/img/species-dog.svg', 1),
('棉花兔', 'rabbit', '软乎乎的兔子，胆子小但很黏人，饿了会轻轻蹭你的手。', 85, 70, 75, 'static/img/species-rabbit.svg', 1),
('赤狐', 'fox', '火红尾巴的小狐狸，机灵又爱撒娇，喜欢躲在窗边晒太阳。', 75, 80, 80, 'static/img/species-fox.svg', 1),
('冰川企鹅', 'penguin', '走路一摇一摆的小企鹅，怕热，最喜欢趴在冰凉的地板上。', 80, 75, 85, 'static/img/species-penguin.svg', 1),
('金丝仓鼠', 'hamster', '圆滚滚的仓鼠，腮帮子能塞下好多零食，夜里最活跃。', 90, 75, 70, 'static/img/species-hamster.svg', 1),
('短腿柯基', 'corgi', '小短腿跑得飞快，屁股一扭一扭，热情得像个小太阳。', 75, 90, 80, 'static/img/species-corgi.svg', 1),
('竹林熊猫', 'panda', '慢吞吞的熊猫，最爱抱着竹子打滚，对什么都很好奇。', 85, 70, 85, 'static/img/species-panda.svg', 1),
('银斑龙猫', 'chinchilla', '毛茸茸的龙猫，胆子很小，洗澡时会在浴沙里滚来滚去。', 80, 70, 80, 'static/img/species-chinchilla.svg', 1);

-- 道具
INSERT INTO item (name, description, hunger_delta, mood_delta, health_delta, price, image_path, on_shelf) VALUES
('香脆小鱼干', '猫科宠物最爱的零食，能明显缓解饥饿。', 25, 5, 0, 20, 'static/img/item-fish.svg', 1),
('毛线球', '滚来滚去的毛线球，能让宠物开心很久。', -5, 25, 0, 25, 'static/img/item-yarn.svg', 1),
('营养膏', '补充体力的营养膏，适合身体虚弱的宠物。', 5, 0, 25, 35, 'static/img/item-paste.svg', 1),
('万能药剂', '全面恢复状态，答辩演示必备。', 10, 10, 20, 50, 'static/img/item-potion.svg', 1),
('薄荷糖', '清凉的薄荷糖，提神又解闷。', 0, 15, 5, 15, 'static/img/item-mint.svg', 1);

-- 背包
INSERT INTO user_item (user_id, item_id, quantity) VALUES
(2, 1, 5), (2, 2, 5), (2, 3, 3), (2, 4, 1),
(3, 2, 3), (3, 3, 2);

-- 宠物
INSERT INTO pet (owner_id, species_id, nickname, hunger, mood, health, exp, level, intimacy, room_theme, accessory, collar_color, room_props, status, last_interact_time, last_settle_time, is_public) VALUES
(2, 1, '星星', 80, 80, 80, 20, 3, 60, 'forest', 'bow,glasses', 'mint', 'ball,frame', 'NORMAL', NOW(), NOW(), 1),
(2, 2, '毛毛', 70, 85, 80, 40, 2, 35, 'cream', '', 'peach', 'ball', 'NORMAL', NOW(), NOW(), 0),
(3, 3, '团子', 85, 70, 75, 10, 1, 12, 'night', 'star,scarf', 'lavender', 'garland', 'NORMAL', NOW(), NOW(), 1);

-- 培养日记演示
INSERT INTO care_diary (pet_id, user_id, action_type, item_id, change_summary, remark, create_time) VALUES
(1, 2, 'ADOPT', NULL, '领养了星尘猫，初始属性 80/80/80', '欢迎回家', NOW() - INTERVAL 2 DAY),
(1, 2, 'FEED', NULL, '饥饿 +15，心情 +2，健康 +2', '吃得很快', NOW() - INTERVAL 1 DAY);

-- 内心日记演示
INSERT INTO inner_diary (pet_id, rule_tag, content, create_time) VALUES
(1, 'NORMAL', '今天窗外的光很温柔，我趴在垫子上看了很久。', NOW() - INTERVAL 6 HOUR),
(1, 'HAPPY', '主人今天摸了我的头，尾巴忍不住翘起来了。', NOW() - INTERVAL 3 HOUR);

-- 主人心得演示
INSERT INTO owner_journal (user_id, pet_id, title, content, is_public, audit_status, create_time) VALUES
(2, 1, '星星来到我家的第一周', '给它取名叫星星，因为它总喜欢盯着窗外。这一周它学会了自己找窝，也会在我写作业时安静地趴在旁边。', 1, 'APPROVED', NOW() - INTERVAL 1 DAY),
(2, 1, '一些只给自己看的话', '今天有点累，但看到星星就觉得还好。', 0, 'PRIVATE', NOW() - INTERVAL 5 HOUR),
(3, 3, '团子的第一次洗澡', '团子怕水，洗澡的时候一直往我怀里钻，最后还是顺利洗完了。', 1, 'PENDING', NOW() - INTERVAL 2 HOUR);

-- 图鉴演示
INSERT INTO handbook (user_id, hand_type, ref_key, first_time) VALUES
(2, 'SPECIES', '1', NOW() - INTERVAL 2 DAY),
(2, 'SPECIES', '2', NOW() - INTERVAL 1 DAY),
(2, 'ITEM', '1', NOW() - INTERVAL 2 DAY),
(2, 'STATUS', 'NORMAL', NOW() - INTERVAL 2 DAY);

-- 成就定义
INSERT INTO achievement (code, name, description, icon, sort_no) VALUES
('FIRST_HOME', '安家啦', '领养第一只宠物', '⌂', 1),
('LEVEL_5', '长大了一岁', '宠物达到 5 级', '★', 2),
('CARE_20', '细心照料', '累计记录 20 条培养日记', '✎', 3),
('JOURNAL_3', '手账作者', '累计 3 篇心得通过审核', '♡', 4),
('SPECIES_3', '毛孩子之家', '拥有 3 种不同的宠物', '✿', 5),
('INTIMACY_100', '形影不离', '任意宠物亲密度达到 100', '♛', 6);

-- 举报演示
INSERT INTO report (reporter_id, target_type, target_id, reason, status, create_time) VALUES
(3, 'JOURNAL', 1, '内容看起来像广告，请管理员核实', 'PENDING', NOW() - INTERVAL 1 HOUR);

-- 内心日记模板（每种情况至少 3 句）
INSERT INTO inner_template (rule_tag, content) VALUES
('HUNGRY', '肚子在咕咕叫了，主人是不是把我忘了……'),
('HUNGRY', '我把食盆推到了门口，这样主人一回来就能看见。'),
('HUNGRY', '好想吃小鱼干，哪怕一小口也好。'),
('FED', '吃饱了，连尾巴尖都是满足的。'),
('FED', '今天的饭特别香，我要把这份好心情记下来。'),
('FED', '谢谢主人，我会乖乖的。'),
('HAPPY', '心里像开了一朵小花，忍不住想蹦两下。'),
('HAPPY', '今天的阳光和主人都刚刚好。'),
('HAPPY', '我想把这份开心分给路过的每一个人。'),
('MISS', '主人多久没来了？我把耳朵贴在门上听了很久。'),
('MISS', '其实我不需要很多玩具，只想你多坐一会儿。'),
('MISS', '窗外的影子都像你，可一靠近又不是。'),
('ITEM', '这个新玩具的味道真好闻，我要藏起来。'),
('ITEM', '用道具之后浑身都轻快了，谢谢主人。'),
('ITEM', '我把最喜欢的东西放在窝边，等你来看。'),
('WEAK', '有点没力气，连叫一声都好费劲。'),
('WEAK', '我缩在角落里，希望主人能发现我。'),
('WEAK', '是不是我做得不够好，才这么难受……'),
('NORMAL', '今天也是平平淡淡的一天，但我很安心。'),
('NORMAL', '我数了数窗外的云，一共有七朵。'),
('NORMAL', '安静地待着也很好，只要你在附近。'),
('PLAY', '刚刚玩得好开心，现在有点困了。'),
('PLAY', '原来追着跑是这么快乐的事。'),
('PLAY', '下次还要一起玩，说好了。');
