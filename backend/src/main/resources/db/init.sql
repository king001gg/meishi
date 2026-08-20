-- Delicious网站 数据库初始化脚本
-- 创建数据库
CREATE DATABASE IF NOT EXISTS delicious DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE delicious;

-- 用户表
CREATE TABLE IF NOT EXISTS `user` (
    `id`          BIGINT       NOT NULL COMMENT '用户ID',
    `username`    VARCHAR(50)  NOT NULL COMMENT '用户名',
    `password`    VARCHAR(255) NOT NULL COMMENT '密码(BCrypt加密)',
    `nickname`    VARCHAR(50)  DEFAULT NULL COMMENT '昵称',
    `avatar`      VARCHAR(255) DEFAULT NULL COMMENT '头像URL',
    `role`        VARCHAR(20)  NOT NULL DEFAULT 'USER' COMMENT '角色: USER/ADMIN',
    `created_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- 分类表
CREATE TABLE IF NOT EXISTS `category` (
    `id`         BIGINT      NOT NULL COMMENT '分类ID',
    `name`       VARCHAR(50) NOT NULL COMMENT '分类名称',
    `sort_order` INT         DEFAULT 0 COMMENT '排序',
    `created_at` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='分类表';

-- 菜谱表
CREATE TABLE IF NOT EXISTS `recipe` (
    `id`           BIGINT       NOT NULL COMMENT '菜谱ID',
    `title`        VARCHAR(100) NOT NULL COMMENT '标题',
    `description`  TEXT         DEFAULT NULL COMMENT '简介',
    `cover_image`  VARCHAR(255) DEFAULT NULL COMMENT '封面图URL',
    `cooking_time` INT          DEFAULT NULL COMMENT '烹饪时长(分钟)',
    `difficulty`   TINYINT      DEFAULT 1 COMMENT '难度: 1简单/2中等/3困难',
    `servings`     INT          DEFAULT NULL COMMENT '几人份',
    `steps`        JSON         DEFAULT NULL COMMENT '烹饪步骤(JSON数组)',
    `category_id`  BIGINT       DEFAULT NULL COMMENT '分类ID',
    `user_id`      BIGINT       NOT NULL COMMENT '发布者ID',
    `status`       VARCHAR(20)  NOT NULL DEFAULT 'PUBLISHED' COMMENT '状态: DRAFT/PUBLISHED',
    `view_count`   INT          NOT NULL DEFAULT 0 COMMENT '浏览量',
    `created_at`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_category_id` (`category_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_title` (`title`),
    KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='菜谱表';

-- 食材表
CREATE TABLE IF NOT EXISTS `ingredient` (
    `id`          BIGINT       NOT NULL COMMENT '食材ID',
    `name`        VARCHAR(50)  NOT NULL COMMENT '食材名称',
    `image`       VARCHAR(255) DEFAULT NULL COMMENT '图片URL',
    `description` TEXT         DEFAULT NULL COMMENT '食材描述',
    `user_id`     BIGINT       NOT NULL COMMENT '上传者ID',
    `created_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='食材表';

-- 菜谱-食材关联表
CREATE TABLE IF NOT EXISTS `recipe_ingredient` (
    `id`            BIGINT       NOT NULL COMMENT '关联ID',
    `recipe_id`     BIGINT       NOT NULL COMMENT '菜谱ID',
    `ingredient_id` BIGINT       NOT NULL COMMENT '食材ID',
    `amount`        VARCHAR(50)  DEFAULT NULL COMMENT '用量',
    `unit`          VARCHAR(20)  DEFAULT NULL COMMENT '单位(克/个/勺等)',
    `sort_order`    INT          DEFAULT 0 COMMENT '排序',
    `created_at`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_recipe_id` (`recipe_id`),
    KEY `idx_ingredient_id` (`ingredient_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='菜谱-食材关联表';

-- 收藏表
CREATE TABLE IF NOT EXISTS `favorite` (
    `id`         BIGINT   NOT NULL COMMENT '收藏ID',
    `user_id`    BIGINT   NOT NULL COMMENT '用户ID',
    `recipe_id`  BIGINT   NOT NULL COMMENT '菜谱ID',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_recipe` (`user_id`, `recipe_id`),
    KEY `idx_recipe_id` (`recipe_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='收藏表';

-- 点赞表
CREATE TABLE IF NOT EXISTS `like_record` (
    `id`         BIGINT   NOT NULL COMMENT '点赞ID',
    `user_id`    BIGINT   NOT NULL COMMENT '用户ID',
    `recipe_id`  BIGINT   NOT NULL COMMENT '菜谱ID',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '点赞时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_recipe` (`user_id`, `recipe_id`),
    KEY `idx_recipe_id` (`recipe_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='点赞表';

-- AI 对话历史表
CREATE TABLE IF NOT EXISTS `chat_history` (
    `id`         BIGINT      NOT NULL COMMENT '消息ID',
    `user_id`    BIGINT      DEFAULT NULL COMMENT '用户ID(游客为NULL)',
    `session_id` VARCHAR(64) NOT NULL COMMENT '会话ID',
    `role`       VARCHAR(20) NOT NULL COMMENT '角色: user/assistant',
    `content`    TEXT        NOT NULL COMMENT '消息内容',
    `msg_type`   VARCHAR(20) DEFAULT 'text' COMMENT '消息类型: text/recipe',
    `created_at` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_chat_user_session` (`user_id`, `session_id`),
    KEY `idx_chat_session` (`session_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='AI对话历史表';

-- 插入默认管理员 (密码: admin123, BCrypt加密)
INSERT INTO `user` (`id`, `username`, `password`, `nickname`, `role`) VALUES
(1, 'admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh', '管理员', 'ADMIN');
