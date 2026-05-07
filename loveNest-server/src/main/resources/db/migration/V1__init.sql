CREATE DATABASE IF NOT EXISTS love_nest DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE love_nest;

-- User table
CREATE TABLE `user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `username` VARCHAR(64) NOT NULL,
    `password` VARCHAR(256) NOT NULL,
    `nickname` VARCHAR(64) DEFAULT '',
    `avatar` VARCHAR(512) DEFAULT '',
    `couple_status` INT DEFAULT 0 COMMENT '0=single,1=bound',
    `couple_id` BIGINT DEFAULT NULL,
    `invite_code` VARCHAR(16) DEFAULT NULL,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` INT DEFAULT 0,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    UNIQUE KEY `uk_invite_code` (`invite_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Couple table
CREATE TABLE `couple` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user1_id` BIGINT NOT NULL,
    `user2_id` BIGINT NOT NULL,
    `start_date` DATE DEFAULT NULL,
    `status` INT DEFAULT 1 COMMENT '1=active,0=inactive',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_user1` (`user1_id`),
    KEY `idx_user2` (`user2_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Moment table
CREATE TABLE `moment` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `couple_id` BIGINT NOT NULL,
    `author_id` BIGINT NOT NULL,
    `content` TEXT NOT NULL,
    `mood` VARCHAR(32) DEFAULT 'normal',
    `location` VARCHAR(256) DEFAULT '',
    `moment_date` DATE DEFAULT NULL,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `deleted` INT DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_couple_id` (`couple_id`),
    KEY `idx_moment_date` (`moment_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Moment photos
CREATE TABLE `moment_photo` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `moment_id` BIGINT NOT NULL,
    `url` VARCHAR(512) NOT NULL,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_moment_id` (`moment_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Love letters
CREATE TABLE `love_letter` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `couple_id` BIGINT NOT NULL,
    `sender_id` BIGINT NOT NULL,
    `title` VARCHAR(256) DEFAULT '',
    `content` TEXT NOT NULL,
    `is_secret` INT DEFAULT 0,
    `is_read` INT DEFAULT 0,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `deleted` INT DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_couple_id` (`couple_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Anniversary
CREATE TABLE `anniversary` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `couple_id` BIGINT NOT NULL,
    `title` VARCHAR(256) NOT NULL,
    `type` VARCHAR(64) DEFAULT 'custom' COMMENT 'first_meet,together,birthday,custom',
    `date` DATE NOT NULL,
    `description` VARCHAR(512) DEFAULT '',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `deleted` INT DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_couple_id` (`couple_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Album
CREATE TABLE `album` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `couple_id` BIGINT NOT NULL,
    `name` VARCHAR(128) NOT NULL,
    `cover_url` VARCHAR(512) DEFAULT '',
    `description` VARCHAR(512) DEFAULT '',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `deleted` INT DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_couple_id` (`couple_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Album photos
CREATE TABLE `album_photo` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `album_id` BIGINT NOT NULL,
    `url` VARCHAR(512) NOT NULL,
    `caption` VARCHAR(256) DEFAULT '',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_album_id` (`album_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Time capsule
CREATE TABLE `time_capsule` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `couple_id` BIGINT NOT NULL,
    `author_id` BIGINT NOT NULL,
    `title` VARCHAR(256) DEFAULT '',
    `content` TEXT NOT NULL,
    `photo_url` VARCHAR(512) DEFAULT '',
    `unlock_date` DATE NOT NULL,
    `is_unlocked` INT DEFAULT 0,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `deleted` INT DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_couple_id` (`couple_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Wish items
CREATE TABLE `wish_item` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `couple_id` BIGINT NOT NULL,
    `proposer_id` BIGINT NOT NULL,
    `title` VARCHAR(256) NOT NULL,
    `description` VARCHAR(512) DEFAULT '',
    `category` VARCHAR(64) DEFAULT 'other',
    `priority` INT DEFAULT 0,
    `status` VARCHAR(32) DEFAULT 'todo' COMMENT 'todo,doing,done',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `deleted` INT DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_couple_id` (`couple_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Diary entries
CREATE TABLE `diary_entry` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `couple_id` BIGINT NOT NULL,
    `author_id` BIGINT NOT NULL,
    `content` TEXT NOT NULL,
    `mood` VARCHAR(32) DEFAULT 'normal',
    `weather` VARCHAR(32) DEFAULT '',
    `diary_date` DATE NOT NULL,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `deleted` INT DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_couple_id_date` (`couple_id`, `diary_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
