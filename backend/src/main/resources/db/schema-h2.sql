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
