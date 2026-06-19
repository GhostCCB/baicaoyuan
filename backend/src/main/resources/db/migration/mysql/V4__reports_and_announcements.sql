-- Idempotent migration for report and announcement tables introduced in the demo schema.

CREATE TABLE IF NOT EXISTS `health_report` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `elderly_id` BIGINT NOT NULL,
  `period` VARCHAR(50) DEFAULT NULL,
  `report_date` DATETIME DEFAULT NULL,
  `summary` TEXT DEFAULT NULL,
  `analysis` TEXT DEFAULT NULL,
  `suggestion` TEXT DEFAULT NULL,
  `ai_generated` VARCHAR(20) DEFAULT NULL,
  `status` VARCHAR(20) DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` INT NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_health_report_elderly` (`elderly_id`, `period`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='老人健康报告';

CREATE TABLE IF NOT EXISTS `announcement` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `title` VARCHAR(100) NOT NULL,
  `content` TEXT DEFAULT NULL,
  `center_id` BIGINT DEFAULT NULL,
  `type` VARCHAR(30) DEFAULT NULL,
  `publish_time` DATETIME DEFAULT NULL,
  `expire_time` DATETIME DEFAULT NULL,
  `priority` INT DEFAULT 0,
  `status` VARCHAR(20) DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` INT NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_announcement_center` (`center_id`, `status`, `deleted`),
  KEY `idx_announcement_publish` (`publish_time`, `expire_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='机构公告';
