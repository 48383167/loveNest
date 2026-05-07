-- Drop couple table
DROP TABLE IF EXISTS `couple`;

-- Modify user table: remove couple-related columns
ALTER TABLE `user` DROP COLUMN `couple_status`;
ALTER TABLE `user` DROP COLUMN `couple_id`;
ALTER TABLE `user` DROP COLUMN `invite_code`;

-- Change couple_id to user_id in all tables
ALTER TABLE `moment` CHANGE COLUMN `couple_id` `user_id` BIGINT NOT NULL;
ALTER TABLE `love_letter` CHANGE COLUMN `couple_id` `user_id` BIGINT NOT NULL;
ALTER TABLE `anniversary` CHANGE COLUMN `couple_id` `user_id` BIGINT NOT NULL;
ALTER TABLE `album` CHANGE COLUMN `couple_id` `user_id` BIGINT NOT NULL;
ALTER TABLE `time_capsule` CHANGE COLUMN `couple_id` `user_id` BIGINT NOT NULL;
ALTER TABLE `wish_item` CHANGE COLUMN `couple_id` `user_id` BIGINT NOT NULL;
ALTER TABLE `diary_entry` CHANGE COLUMN `couple_id` `user_id` BIGINT NOT NULL;

-- Add indexes on user_id
CREATE INDEX `idx_user_id` ON `moment` (`user_id`);
CREATE INDEX `idx_user_id` ON `love_letter` (`user_id`);
CREATE INDEX `idx_user_id` ON `anniversary` (`user_id`);
CREATE INDEX `idx_user_id` ON `album` (`user_id`);
CREATE INDEX `idx_user_id` ON `time_capsule` (`user_id`);
CREATE INDEX `idx_user_id` ON `wish_item` (`user_id`);
CREATE INDEX `idx_user_id` ON `diary_entry` (`user_id`);

-- Create share_token table
CREATE TABLE `share_token` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL,
    `token` VARCHAR(64) NOT NULL,
    `password` VARCHAR(256) DEFAULT '',
    `expires_at` DATETIME DEFAULT NULL,
    `view_count` BIGINT DEFAULT 0,
    `status` INT DEFAULT 1 COMMENT '1=active,0=disabled',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_token` (`token`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
