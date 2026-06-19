-- 百草园数据库初始化脚本
-- 创建日期: 2026-06-03

-- 创建 sys_user 表
CREATE TABLE IF NOT EXISTS `sys_user` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `username` VARCHAR(50) NOT NULL COMMENT '用户名',
  `password` VARCHAR(255) NOT NULL COMMENT '密码(BCrypt加密)',
  `real_name` VARCHAR(50) DEFAULT NULL COMMENT '真实姓名',
  `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
  `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
  `gender` INT DEFAULT NULL COMMENT '性别: 0-未知, 1-男, 2-女',
  `avatar` VARCHAR(255) DEFAULT NULL COMMENT '头像URL',
  `role` VARCHAR(20) NOT NULL COMMENT '角色: admin/center_admin/caregiver/elderly/family',
  `center_id` BIGINT DEFAULT NULL COMMENT '养老中心ID',
  `status` INT NOT NULL DEFAULT 1 COMMENT '状态: 0-禁用, 1-正常',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` INT NOT NULL DEFAULT 0 COMMENT '逻辑删除: 0-未删除, 1-已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统用户表';

-- 插入管理员账号 (密码: admin123)
INSERT IGNORE INTO `sys_user` (`username`, `password`, `real_name`, `role`, `status`) VALUES
('admin', '$2a$10$SHdg8Wb.iwZVlnsz8NAgcO6zJzq80RkwRoULJneBnxybhJ7cAAPgO', '系统管理员', 'admin', 1);

-- 插入家属测试账号 (密码: 123)
INSERT IGNORE INTO `sys_user` (`username`, `password`, `real_name`, `role`, `status`) VALUES
('123', '$2a$10$yuohUfvg0aPL75puTy83remexoviEjJe6J.nKzvNMEXQ5EJsp1yvi', '测试家属', 'family', 1);

-- 插入护工测试账号 (密码: caregiver123)
INSERT IGNORE INTO `sys_user` (`username`, `password`, `real_name`, `role`, `status`) VALUES
('caregiver', '$2a$10$KBnlxfRY5fTFEkTqLwJLUOY8i5qVAv.5uoRWcsN4eyxETNJfaKSkm', '护工张三', 'caregiver', 1);

-- 插入中心管理员测试账号 (密码: center123)
INSERT IGNORE INTO `sys_user` (`username`, `password`, `real_name`, `role`, `status`) VALUES
('center', '$2a$10$lvviuKoAR6Cee9yLmz03y.YbSegXtpWGC4aXU9yH0tcRK3ibEXNL2', '中心管理员李四', 'center_admin', 1);

-- 插入老人测试账号 (密码: elderly123)
INSERT IGNORE INTO `sys_user` (`username`, `password`, `real_name`, `role`, `status`) VALUES
('elderly', '$2a$10$TjmMAmW1pfQXRinfMLlZN.7h3zpL3PB0uITt0Xr81w/jNB5rFhDXS', '王奶奶', 'elderly', 1);

CREATE TABLE IF NOT EXISTS `activity_center` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `name` VARCHAR(100) NOT NULL,
  `address` VARCHAR(255) DEFAULT NULL,
  `contact` VARCHAR(50) DEFAULT NULL,
  `phone` VARCHAR(20) DEFAULT NULL,
  `description` VARCHAR(500) DEFAULT NULL,
  `elderly_count` INT NOT NULL DEFAULT 0,
  `caregiver_count` INT NOT NULL DEFAULT 0,
  `status` VARCHAR(20) NOT NULL DEFAULT 'active',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` INT NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_center_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='养老机构';

INSERT INTO `activity_center`
  (`name`, `address`, `contact`, `phone`, `description`, `elderly_count`, `caregiver_count`, `status`)
SELECT
  '百草园示范养老院', '北京市百草园路 1 号', '李主任', '010-88886666',
  '用于本地开发与管理员流程验证的示范养老机构', 0, 0, 'active'
WHERE NOT EXISTS (
  SELECT 1 FROM `activity_center` WHERE `name` = '百草园示范养老院' AND `deleted` = 0
);

SET @demo_center_id = (
  SELECT `id` FROM `activity_center` WHERE `name` = '百草园示范养老院' AND `deleted` = 0 LIMIT 1
);

UPDATE `sys_user`
SET `center_id` = @demo_center_id
WHERE `username` IN ('caregiver', 'center', 'elderly') AND `center_id` IS NULL;

CREATE TABLE IF NOT EXISTS `elderly` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `name` VARCHAR(50) NOT NULL,
  `gender` INT DEFAULT 0,
  `birth_date` DATE DEFAULT NULL,
  `id_card` VARCHAR(30) DEFAULT NULL,
  `phone` VARCHAR(20) DEFAULT NULL,
  `address` VARCHAR(255) DEFAULT NULL,
  `room_number` VARCHAR(50) DEFAULT NULL,
  `bed_number` VARCHAR(50) DEFAULT NULL,
  `care_level` VARCHAR(30) DEFAULT NULL,
  `emergency_contact` VARCHAR(50) DEFAULT NULL,
  `emergency_phone` VARCHAR(20) DEFAULT NULL,
  `medical_history` TEXT,
  `allergies` TEXT,
  `health_status` VARCHAR(20) DEFAULT 'normal',
  `center_id` BIGINT NOT NULL,
  `caregiver_id` BIGINT DEFAULT NULL,
  `photo` VARCHAR(255) DEFAULT NULL,
  `status` INT NOT NULL DEFAULT 1,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` INT NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_elderly_center_status` (`center_id`, `status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='老人档案';

CREATE TABLE IF NOT EXISTS `activity` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `title` VARCHAR(100) NOT NULL,
  `description` TEXT,
  `center_id` BIGINT NOT NULL,
  `location` VARCHAR(100) DEFAULT NULL,
  `start_time` DATETIME NOT NULL,
  `end_time` DATETIME DEFAULT NULL,
  `max_participants` INT DEFAULT 0,
  `current_participants` INT NOT NULL DEFAULT 0,
  `status` VARCHAR(20) NOT NULL DEFAULT 'upcoming',
  `cover_image` VARCHAR(255) DEFAULT NULL,
  `summary` TEXT,
  `feedback_images` TEXT,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` INT NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_activity_center_time` (`center_id`, `start_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='机构活动';

CREATE TABLE IF NOT EXISTS `activity_sign_in` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `activity_id` BIGINT NOT NULL,
  `elderly_id` BIGINT NOT NULL,
  `sign_in_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `status` VARCHAR(20) DEFAULT 'signed',
  `remark` VARCHAR(255) DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `deleted` INT NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_activity_elderly` (`activity_id`, `elderly_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='活动签到';

CREATE TABLE IF NOT EXISTS `caregiver_schedule` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `caregiver_id` BIGINT NOT NULL,
  `center_id` BIGINT NOT NULL,
  `work_date` VARCHAR(10) NOT NULL,
  `shift_type` VARCHAR(20) NOT NULL,
  `sign_in_time` DATETIME DEFAULT NULL,
  `sign_in_status` VARCHAR(20) DEFAULT NULL,
  `late_minutes` INT DEFAULT 0,
  `sign_in_latitude` DOUBLE DEFAULT NULL,
  `sign_in_longitude` DOUBLE DEFAULT NULL,
  `sign_out_time` DATETIME DEFAULT NULL,
  `sign_out_status` VARCHAR(20) DEFAULT NULL,
  `early_leave_minutes` INT DEFAULT 0,
  `status` VARCHAR(20) NOT NULL DEFAULT 'scheduled',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` INT NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_schedule_center_date` (`center_id`, `work_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='护理人员排班';

CREATE TABLE IF NOT EXISTS `caregiver_task` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `caregiver_id` BIGINT NOT NULL,
  `elderly_id` BIGINT DEFAULT NULL,
  `activity_id` BIGINT DEFAULT NULL,
  `task_type` VARCHAR(30) NOT NULL,
  `title` VARCHAR(100) NOT NULL,
  `description` TEXT,
  `scheduled_time` DATETIME NOT NULL,
  `completed_time` DATETIME DEFAULT NULL,
  `status` VARCHAR(20) NOT NULL DEFAULT 'pending',
  `remark` VARCHAR(500) DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` INT NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_task_caregiver_time` (`caregiver_id`, `scheduled_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='护理任务';

CREATE TABLE IF NOT EXISTS `caregiver_elderly_assignment` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `caregiver_id` BIGINT NOT NULL,
  `elderly_id` BIGINT NOT NULL,
  `center_id` BIGINT NOT NULL,
  `assignment_type` VARCHAR(20) NOT NULL DEFAULT 'shift',
  `status` INT NOT NULL DEFAULT 1,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `deleted` INT NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_caregiver_elderly_type` (`caregiver_id`, `elderly_id`, `assignment_type`),
  KEY `idx_assignment_caregiver` (`caregiver_id`, `status`),
  KEY `idx_assignment_elderly` (`elderly_id`, `status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='护工老人服务关系';

CREATE TABLE IF NOT EXISTS `family_elderly_relation` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `family_user_id` BIGINT NOT NULL,
  `elderly_id` BIGINT NOT NULL,
  `relation` VARCHAR(30) NOT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `deleted` INT NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_family_elderly` (`family_user_id`, `elderly_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='家属老人关联';

CREATE TABLE IF NOT EXISTS `health_log` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `elderly_id` BIGINT NOT NULL,
  `heart_rate` DOUBLE DEFAULT NULL,
  `temperature` DOUBLE DEFAULT NULL,
  `blood_pressure_high` DOUBLE DEFAULT NULL,
  `blood_pressure_low` DOUBLE DEFAULT NULL,
  `blood_oxygen` DOUBLE DEFAULT NULL,
  `record_time` DATETIME NOT NULL,
  `data_source` VARCHAR(30) DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_health_elderly_time` (`elderly_id`, `record_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='健康记录';

CREATE TABLE IF NOT EXISTS `health_alert` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `elderly_id` BIGINT NOT NULL,
  `alert_type` VARCHAR(30) NOT NULL,
  `alert_level` VARCHAR(20) NOT NULL,
  `message` VARCHAR(255) NOT NULL,
  `value` DOUBLE DEFAULT NULL,
  `threshold` DOUBLE DEFAULT NULL,
  `status` VARCHAR(20) NOT NULL DEFAULT 'pending',
  `handler_id` BIGINT DEFAULT NULL,
  `handle_remark` VARCHAR(500) DEFAULT NULL,
  `handle_time` DATETIME DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` INT NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_alert_elderly_status` (`elderly_id`, `status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='健康预警';

CREATE TABLE IF NOT EXISTS `family_alert_read` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `family_user_id` BIGINT NOT NULL,
  `alert_id` BIGINT NOT NULL,
  `read_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_family_alert_read` (`family_user_id`, `alert_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='家属告警已读记录';

CREATE TABLE IF NOT EXISTS `family_message` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `elderly_id` BIGINT NOT NULL,
  `family_user_id` BIGINT NOT NULL,
  `receiver_user_id` BIGINT NOT NULL,
  `target_type` VARCHAR(20) NOT NULL COMMENT 'caregiver/manager',
  `content` VARCHAR(500) NOT NULL,
  `status` VARCHAR(20) NOT NULL DEFAULT 'sent',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` INT NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_family_message_family_elderly` (`family_user_id`, `elderly_id`, `create_time`),
  KEY `idx_family_message_receiver` (`receiver_user_id`, `status`, `create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='家属站内留言';

CREATE TABLE IF NOT EXISTS `system_operation_log` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `operator_id` BIGINT DEFAULT NULL,
  `username` VARCHAR(50) DEFAULT NULL,
  `role` VARCHAR(20) DEFAULT NULL,
  `center_id` BIGINT DEFAULT NULL,
  `action` VARCHAR(50) NOT NULL,
  `resource_type` VARCHAR(50) DEFAULT NULL,
  `resource_id` BIGINT DEFAULT NULL,
  `request_method` VARCHAR(10) DEFAULT NULL,
  `request_path` VARCHAR(255) DEFAULT NULL,
  `result` VARCHAR(20) DEFAULT 'success',
  `description` VARCHAR(500) DEFAULT NULL,
  `client_ip` VARCHAR(64) DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_operation_time` (`create_time`),
  KEY `idx_operation_center` (`center_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统操作日志';

CREATE TABLE IF NOT EXISTS `system_config` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `config_key` VARCHAR(100) NOT NULL,
  `display_name` VARCHAR(100) NOT NULL,
  `config_value` VARCHAR(500) DEFAULT NULL,
  `value_type` VARCHAR(20) NOT NULL DEFAULT 'string',
  `description` VARCHAR(500) DEFAULT NULL,
  `editable` INT NOT NULL DEFAULT 1,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_config_key` (`config_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='安全白名单系统配置';

INSERT IGNORE INTO `system_config`
  (`config_key`, `display_name`, `config_value`, `value_type`, `description`, `editable`)
VALUES
  ('platform.display_name', '平台名称', '百草园智慧养老', 'string', '后台顶部展示的平台名称', 1),
  ('alerts.default_threshold', '默认预警阈值', 'warning', 'string', '新预警的默认关注级别', 1),
  ('dashboard.refresh_seconds', '工作台刷新间隔', '60', 'number', '管理员工作台自动刷新秒数', 1);
