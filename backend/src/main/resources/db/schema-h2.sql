-- Delicious网站 H2 数据库初始化 (开发环境)
-- H2 以 MySQL 兼容模式运行

-- 用户表
CREATE TABLE IF NOT EXISTS `user` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT,
    `username`    VARCHAR(50)  NOT NULL,
    `password`    VARCHAR(255) NOT NULL,
    `nickname`    VARCHAR(50)  DEFAULT NULL,
    `avatar`      VARCHAR(255) DEFAULT NULL,
    `role`        VARCHAR(20)  NOT NULL DEFAULT 'USER',
    `created_at`  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`)
);

-- 分类表
CREATE TABLE IF NOT EXISTS `category` (
    `id`         BIGINT      NOT NULL AUTO_INCREMENT,
    `name`       VARCHAR(50) NOT NULL,
    `sort_order` INT         DEFAULT 0,
    `created_at` TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_name` (`name`)
);

-- 菜谱表 (H2 MySQL 模式下 TEXT 替代 JSON)
CREATE TABLE IF NOT EXISTS `recipe` (
    `id`           BIGINT       NOT NULL AUTO_INCREMENT,
    `title`        VARCHAR(100) NOT NULL,
    `description`  TEXT         DEFAULT NULL,
    `cover_image`  VARCHAR(255) DEFAULT NULL,
    `cooking_time` INT          DEFAULT NULL,
    `difficulty`   TINYINT      DEFAULT 1,
    `servings`     INT          DEFAULT NULL,
    `steps`        TEXT         DEFAULT NULL,
    `category_id`  BIGINT       DEFAULT NULL,
    `user_id`      BIGINT       NOT NULL,
    `status`       VARCHAR(20)  NOT NULL DEFAULT 'PUBLISHED',
    `view_count`   INT          NOT NULL DEFAULT 0,
    `created_at`   TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`   TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_recipe_category_id` (`category_id`),
    KEY `idx_recipe_user_id` (`user_id`),
    KEY `idx_recipe_title` (`title`)
);

-- 食材表
CREATE TABLE IF NOT EXISTS `ingredient` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT,
    `name`        VARCHAR(50)  NOT NULL,
    `image`       VARCHAR(255) DEFAULT NULL,
    `description` TEXT         DEFAULT NULL,
    `user_id`     BIGINT       NOT NULL,
    `created_at`  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_ingredient_user_id` (`user_id`),
    KEY `idx_ingredient_name` (`name`)
);

-- 菜谱-食材关联表
CREATE TABLE IF NOT EXISTS `recipe_ingredient` (
    `id`            BIGINT      NOT NULL AUTO_INCREMENT,
    `recipe_id`     BIGINT      NOT NULL,
    `ingredient_id` BIGINT      NOT NULL,
    `amount`        VARCHAR(50) DEFAULT NULL,
    `unit`          VARCHAR(20) DEFAULT NULL,
    `sort_order`    INT         DEFAULT 0,
    `created_at`    TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_recipe_id` (`recipe_id`),
    KEY `idx_ingredient_id` (`ingredient_id`)
);

-- 收藏表
CREATE TABLE IF NOT EXISTS `favorite` (
    `id`         BIGINT    NOT NULL AUTO_INCREMENT,
    `user_id`    BIGINT    NOT NULL,
    `recipe_id`  BIGINT    NOT NULL,
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_favorite_user_recipe` (`user_id`, `recipe_id`)
);

-- 点赞表
CREATE TABLE IF NOT EXISTS `like_record` (
    `id`         BIGINT    NOT NULL AUTO_INCREMENT,
    `user_id`    BIGINT    NOT NULL,
    `recipe_id`  BIGINT    NOT NULL,
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_like_user_recipe` (`user_id`, `recipe_id`)
);

-- AI 对话历史表
CREATE TABLE IF NOT EXISTS `chat_history` (
    `id`         BIGINT       NOT NULL AUTO_INCREMENT,
    `user_id`    BIGINT       DEFAULT NULL,
    `session_id` VARCHAR(64)  NOT NULL,
    `role`       VARCHAR(20)  NOT NULL,
    `content`    TEXT         NOT NULL,
    `msg_type`   VARCHAR(20)  DEFAULT 'text',
    `created_at` TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_chat_user_session` (`user_id`, `session_id`),
    KEY `idx_chat_session` (`session_id`)
);

-- 默认管理员 (密码: admin123, BCrypt)
INSERT INTO `user` (`id`, `username`, `password`, `nickname`, `role`) VALUES
(1, 'admin', '$2b$10$USi3/./WeqP/Tv/vsUkva.OvvWKF8GGbiIUTAA01Ya19v7W2Mv6v.', '管理员', 'ADMIN');

-- 默认分类
INSERT INTO `category` (`id`, `name`, `sort_order`) VALUES
(1, '家常菜', 1),
(2, '汤羹', 2),
(3, '面食', 3),
(4, '烘焙', 4),
(5, '小吃', 5),
(6, '饮品', 6);

-- ══════════════════════════════════════════════════════════
-- 种子数据：10 道示例菜谱（含食材与用料）
-- ══════════════════════════════════════════════════════════

-- 示例食材
INSERT INTO `ingredient` (`id`, `name`, `user_id`) VALUES
(101, '猪肉', 1), (102, '牛肉', 1), (103, '鸡肉', 1), (104, '鱼', 1),
(105, '鸡蛋', 1), (106, '西红柿', 1), (107, '土豆', 1), (108, '胡萝卜', 1),
(109, '洋葱', 1), (110, '黄瓜', 1), (111, '青菜', 1), (112, '香菇', 1),
(113, '豆腐', 1), (114, '辣椒', 1), (115, '葱', 1), (116, '姜', 1),
(117, '蒜', 1), (118, '面粉', 1), (119, '大米', 1), (120, '柠檬', 1),
(121, '蜂蜜', 1), (122, '生抽', 1), (123, '蚝油', 1), (124, '醋', 1),
(125, '白糖', 1), (126, '盐', 1);

-- 示例菜谱
INSERT INTO `recipe` (`id`, `title`, `description`, `cover_image`, `cooking_time`, `difficulty`, `servings`, `steps`, `category_id`, `user_id`, `status`, `view_count`) VALUES
(1001, '红烧肉', '肥而不腻、入口即化的经典家常红烧肉，色泽红亮，咸甜适中。', '/uploads/seed-1001.jpg', 90, 2, 4, '["五花肉切块，冷水下锅焯水去血沫","锅中放少许油，加入白糖小火炒出糖色","下入肉块翻炒上色，加入姜葱蒜爆香","加入生抽、蚝油和热水没过肉块","大火烧开后转小火炖60分钟","收汁至浓稠，加盐调味出锅"]', 1, 1, 'PUBLISHED', 356),
(1002, '清蒸鲈鱼', '原汁原味的清蒸鱼，肉质鲜嫩，最大程度保留鱼的鲜美。', '/uploads/seed-1002.jpg', 20, 1, 2, '["鱼处理干净，两面划刀，抹盐腌10分钟","姜葱铺在鱼身和鱼腹","水开后上锅大火蒸8-10分钟","倒掉蒸出的腥水，撒上葱丝","淋上热油和生抽即可"]', 1, 1, 'PUBLISHED', 289),
(1003, '西红柿炒鸡蛋', '国民家常菜，酸甜开胃，鸡蛋嫩滑，配米饭绝佳。', '/uploads/seed-1003.jpg', 10, 1, 2, '["鸡蛋打散加少许盐，西红柿切块","热油炒鸡蛋至凝固盛出","锅中留底油下西红柿翻炒出汁","加白糖和盐调味","倒回鸡蛋翻炒均匀，撒葱花出锅"]', 1, 1, 'PUBLISHED', 512),
(1004, '土豆炖牛肉', '牛肉软烂、土豆绵密，汤汁浓郁，暖心下饭的硬菜。', '/uploads/seed-1004.jpg', 100, 2, 4, '["牛肉切块冷水焯水","热油爆香姜片和洋葱","下牛肉翻炒，加生抽上色","加足量热水炖60分钟","加入土豆和胡萝卜块再炖30分钟","加盐调味，大火收汁"]', 1, 1, 'PUBLISHED', 245),
(1005, '香菇炖鸡汤', '汤鲜味美，滋补养身，香菇与鸡肉的鲜味完美融合。', '/uploads/seed-1005.jpg', 70, 1, 3, '["鸡肉切块焯水洗净","香菇提前泡发","鸡肉、姜片、葱结放入砂锅加足量水","大火烧开转小火炖50分钟","加入香菇再炖15分钟","加盐调味即可"]', 2, 1, 'PUBLISHED', 178),
(1006, '酸辣汤', '酸辣开胃，配料丰富，一碗下肚暖身又暖胃。', '/uploads/seed-1006.jpg', 15, 1, 2, '["豆腐、香菇、辣椒切丝","锅中水烧开，下香菇丝煮3分钟","加入豆腐丝，淋入生抽","沿锅边倒入打散的蛋液成蛋花","加醋和盐调味，撒辣椒丝出锅"]', 2, 1, 'PUBLISHED', 134),
(1007, '番茄鸡蛋面', '简单快手的一碗面，番茄酸甜、鸡蛋香嫩，几分钟就能吃上热乎的。', '/uploads/seed-1007.jpg', 15, 1, 1, '["面粉加水和成面团，擀薄切条","西红柿切块，鸡蛋打散","热油炒鸡蛋盛出，下西红柿炒出汁","加水烧开，下入面条煮至熟","加入青菜和鸡蛋，加盐调味，撒葱花"]', 3, 1, 'PUBLISHED', 421),
(1008, '手工白馒头', '松软白嫩的手工馒头，麦香十足，早餐或主食皆宜。', '/uploads/seed-1008.jpg', 120, 2, 4, '["面粉加白糖、盐和温水揉成光滑面团","盖保鲜膜发酵至两倍大","排气揉匀，分成小剂子搓圆","放入蒸锅二次醒发15分钟","大火蒸15分钟，关火焖3分钟再开盖"]', 3, 1, 'PUBLISHED', 96),
(1009, '凉拌黄瓜', '爽脆开胃的夏日小凉菜，酸辣适口，简单快手。', '/uploads/seed-1009.jpg', 10, 1, 2, '["黄瓜拍碎切段，加盐腌5分钟出水","蒜切末、辣椒切圈","调汁：生抽、醋、白糖、蒜末、辣椒圈拌匀","倒掉黄瓜腌出的水，淋上调汁","拌匀即可装盘"]', 5, 1, 'PUBLISHED', 267),
(1010, '蜂蜜柠檬水', '酸甜清爽的养生饮品，补充维C，冰镇后更解暑。', '/uploads/seed-1010.jpg', 5, 1, 1, '["柠檬用盐搓洗表面，切薄片去籽","杯中放入柠檬片","加入蜂蜜和适量温水或冰水","搅拌均匀即可饮用"]', 6, 1, 'PUBLISHED', 88);

-- 示例菜谱用料
INSERT INTO `recipe_ingredient` (`id`, `recipe_id`, `ingredient_id`, `amount`, `unit`, `sort_order`) VALUES
(2001, 1001, 101, '500', '克', 0),
(2002, 1001, 122, '2', '勺', 1),
(2003, 1001, 123, '1', '勺', 2),
(2004, 1001, 125, '2', '勺', 3),
(2005, 1001, 116, '3', '片', 4),
(2006, 1001, 115, '2', '根', 5),
(2007, 1001, 117, '3', '瓣', 6),
(2008, 1001, 126, '适量', NULL, 7),
(2009, 1002, 104, '1', '条', 0),
(2010, 1002, 116, '4', '片', 1),
(2011, 1002, 115, '2', '根', 2),
(2012, 1002, 122, '2', '勺', 3),
(2013, 1002, 126, '少许', NULL, 4),
(2014, 1003, 106, '2', '个', 0),
(2015, 1003, 105, '3', '个', 1),
(2016, 1003, 115, '1', '根', 2),
(2017, 1003, 125, '半勺', NULL, 3),
(2018, 1003, 126, '适量', NULL, 4),
(2019, 1004, 102, '500', '克', 0),
(2020, 1004, 107, '2', '个', 1),
(2021, 1004, 108, '1', '根', 2),
(2022, 1004, 109, '半个', NULL, 3),
(2023, 1004, 116, '3', '片', 4),
(2024, 1004, 122, '2', '勺', 5),
(2025, 1004, 126, '适量', NULL, 6),
(2026, 1005, 103, '半只', NULL, 0),
(2027, 1005, 112, '8', '朵', 1),
(2028, 1005, 116, '4', '片', 2),
(2029, 1005, 115, '1', '根', 3),
(2030, 1005, 126, '适量', NULL, 4),
(2031, 1006, 113, '半块', NULL, 0),
(2032, 1006, 112, '3', '朵', 1),
(2033, 1006, 105, '1', '个', 2),
(2034, 1006, 114, '1', '个', 3),
(2035, 1006, 124, '2', '勺', 4),
(2036, 1006, 122, '1', '勺', 5),
(2037, 1006, 126, '适量', NULL, 6),
(2038, 1007, 118, '150', '克', 0),
(2039, 1007, 106, '1', '个', 1),
(2040, 1007, 105, '1', '个', 2),
(2041, 1007, 111, '2', '棵', 3),
(2042, 1007, 115, '1', '根', 4),
(2043, 1007, 126, '适量', NULL, 5),
(2044, 1008, 118, '500', '克', 0),
(2045, 1008, 125, '1', '勺', 1),
(2046, 1008, 126, '少许', NULL, 2),
(2047, 1009, 110, '2', '根', 0),
(2048, 1009, 117, '3', '瓣', 1),
(2049, 1009, 114, '1', '个', 2),
(2050, 1009, 124, '2', '勺', 3),
(2051, 1009, 122, '1', '勺', 4),
(2052, 1009, 125, '半勺', NULL, 5),
(2053, 1009, 126, '适量', NULL, 6),
(2054, 1010, 120, '1', '个', 0),
(2055, 1010, 121, '2', '勺', 1),
(2056, 1010, 126, '少许', NULL, 2);
