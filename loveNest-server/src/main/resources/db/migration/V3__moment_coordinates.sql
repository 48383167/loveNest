ALTER TABLE `moment`
    ADD COLUMN `longitude` DECIMAL(10, 6) DEFAULT NULL COMMENT 'AMap longitude' AFTER `location`,
    ADD COLUMN `latitude` DECIMAL(10, 6) DEFAULT NULL COMMENT 'AMap latitude' AFTER `longitude`;

CREATE INDEX `idx_moment_coordinates` ON `moment` (`longitude`, `latitude`);
