-- ============================================================
-- 共享自习室预约系统 - 数据库初始化脚本
-- ============================================================

CREATE DATABASE IF NOT EXISTS study_room_booking
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE study_room_booking;

-- ============================================================
-- 1. 用户表
-- ============================================================
CREATE TABLE IF NOT EXISTS `user` (
    `id`            BIGINT       NOT NULL AUTO_INCREMENT,
    `username`      VARCHAR(50)  NOT NULL,
    `password`      VARCHAR(255) NOT NULL COMMENT 'BCrypt encoded',
    `real_name`     VARCHAR(50)  DEFAULT NULL,
    `phone`         VARCHAR(20)  DEFAULT NULL,
    `email`         VARCHAR(100) DEFAULT NULL,
    `role`          VARCHAR(20)  NOT NULL DEFAULT 'USER' COMMENT 'USER or ADMIN',
    `status`        TINYINT      NOT NULL DEFAULT 1 COMMENT '1=active, 0=disabled',
    `create_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 2. 自习室表
-- ============================================================
CREATE TABLE IF NOT EXISTS `room` (
    `id`            BIGINT       NOT NULL AUTO_INCREMENT,
    `name`          VARCHAR(100) NOT NULL,
    `location`      VARCHAR(200) DEFAULT NULL COMMENT 'e.g. Library 3F',
    `capacity`      INT          NOT NULL DEFAULT 0,
    `description`   TEXT         DEFAULT NULL,
    `image_url`     VARCHAR(500) DEFAULT NULL,
    `status`        TINYINT      NOT NULL DEFAULT 1 COMMENT '1=open, 0=closed',
    `create_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 3. 座位表
-- ============================================================
CREATE TABLE IF NOT EXISTS `seat` (
    `id`            BIGINT       NOT NULL AUTO_INCREMENT,
    `room_id`       BIGINT       NOT NULL,
    `seat_number`   VARCHAR(20)  NOT NULL COMMENT 'e.g. A-01',
    `status`        TINYINT      NOT NULL DEFAULT 1 COMMENT '1=available, 0=maintenance',
    `create_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_room_seat` (`room_id`, `seat_number`),
    KEY `idx_room_id` (`room_id`),
    CONSTRAINT `fk_seat_room` FOREIGN KEY (`room_id`) REFERENCES `room`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 4. 时段表
-- ============================================================
CREATE TABLE IF NOT EXISTS `time_slot` (
    `id`            BIGINT       NOT NULL AUTO_INCREMENT,
    `slot_name`     VARCHAR(50)  NOT NULL COMMENT 'e.g. Morning, Afternoon, Evening',
    `start_time`    TIME         NOT NULL,
    `end_time`      TIME         NOT NULL,
    `sort_order`    INT          NOT NULL DEFAULT 0,
    `create_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 5. 预约表
-- ============================================================
CREATE TABLE IF NOT EXISTS `booking` (
    `id`             BIGINT       NOT NULL AUTO_INCREMENT,
    `user_id`        BIGINT       NOT NULL,
    `seat_id`        BIGINT       NOT NULL,
    `room_id`        BIGINT       NOT NULL,
    `time_slot_id`   BIGINT       NOT NULL,
    `booking_date`   DATE         NOT NULL,
    `status`         VARCHAR(20)  NOT NULL DEFAULT 'CONFIRMED'
        COMMENT 'CONFIRMED | CHECKED_IN | COMPLETED | CANCELLED',
    `check_in_time`  DATETIME     DEFAULT NULL,
    `cancel_time`    DATETIME     DEFAULT NULL,
    `create_time`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_seat_date_slot` (`seat_id`, `booking_date`, `time_slot_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_room_id` (`room_id`),
    KEY `idx_booking_date` (`booking_date`),
    CONSTRAINT `fk_booking_user` FOREIGN KEY (`user_id`) REFERENCES `user`(`id`),
    CONSTRAINT `fk_booking_seat` FOREIGN KEY (`seat_id`) REFERENCES `seat`(`id`),
    CONSTRAINT `fk_booking_room` FOREIGN KEY (`room_id`) REFERENCES `room`(`id`),
    CONSTRAINT `fk_booking_slot` FOREIGN KEY (`time_slot_id`) REFERENCES `time_slot`(`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
