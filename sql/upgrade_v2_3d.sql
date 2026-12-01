-- 升级脚本：为宠物种类增加 3D 模型标识，并扩充到 9 种
-- 适用于已经执行过 init.sql 的数据库，只执行一次。
USE petdiary;

ALTER TABLE pet_species
    ADD COLUMN model_key VARCHAR(30) NOT NULL DEFAULT 'cat' AFTER name;

UPDATE pet_species SET model_key = 'cat' WHERE name = '星尘猫';
UPDATE pet_species SET model_key = 'dog' WHERE name = '云朵犬';
UPDATE pet_species SET model_key = 'rabbit' WHERE name = '棉花兔';

INSERT INTO pet_species (name, model_key, description, init_hunger, init_mood, init_health, image_path, enabled) VALUES
('赤狐', 'fox', '火红尾巴的小狐狸，机灵又爱撒娇，喜欢躲在窗边晒太阳。', 75, 80, 80, 'static/img/species-fox.svg', 1),
('冰川企鹅', 'penguin', '走路一摇一摆的小企鹅，怕热，最喜欢趴在冰凉的地板上。', 80, 75, 85, 'static/img/species-penguin.svg', 1),
('金丝仓鼠', 'hamster', '圆滚滚的仓鼠，腮帮子能塞下好多零食，夜里最活跃。', 90, 75, 70, 'static/img/species-hamster.svg', 1),
('短腿柯基', 'corgi', '小短腿跑得飞快，屁股一扭一扭，热情得像个小太阳。', 75, 90, 80, 'static/img/species-corgi.svg', 1),
('竹林熊猫', 'panda', '慢吞吞的熊猫，最爱抱着竹子打滚，对什么都很好奇。', 85, 70, 85, 'static/img/species-panda.svg', 1),
('银斑龙猫', 'chinchilla', '毛茸茸的龙猫，胆子很小，洗澡时会在浴沙里滚来滚去。', 80, 70, 80, 'static/img/species-chinchilla.svg', 1);
