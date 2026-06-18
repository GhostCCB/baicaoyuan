-- Idempotent migration for databases that were created before caregiver operations existed.

SET @add_elderly_room_number = (
  SELECT IF(COUNT(*) = 0,
    'ALTER TABLE elderly ADD COLUMN room_number VARCHAR(50) DEFAULT NULL',
    'SELECT 1')
  FROM information_schema.columns
  WHERE table_schema = DATABASE() AND table_name = 'elderly' AND column_name = 'room_number'
);
PREPARE stmt FROM @add_elderly_room_number;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @add_elderly_bed_number = (
  SELECT IF(COUNT(*) = 0,
    'ALTER TABLE elderly ADD COLUMN bed_number VARCHAR(50) DEFAULT NULL',
    'SELECT 1')
  FROM information_schema.columns
  WHERE table_schema = DATABASE() AND table_name = 'elderly' AND column_name = 'bed_number'
);
PREPARE stmt FROM @add_elderly_bed_number;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @add_elderly_care_level = (
  SELECT IF(COUNT(*) = 0,
    'ALTER TABLE elderly ADD COLUMN care_level VARCHAR(30) DEFAULT NULL',
    'SELECT 1')
  FROM information_schema.columns
  WHERE table_schema = DATABASE() AND table_name = 'elderly' AND column_name = 'care_level'
);
PREPARE stmt FROM @add_elderly_care_level;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @add_schedule_sign_in_status = (
  SELECT IF(COUNT(*) = 0,
    'ALTER TABLE caregiver_schedule ADD COLUMN sign_in_status VARCHAR(20) DEFAULT NULL',
    'SELECT 1')
  FROM information_schema.columns
  WHERE table_schema = DATABASE() AND table_name = 'caregiver_schedule' AND column_name = 'sign_in_status'
);
PREPARE stmt FROM @add_schedule_sign_in_status;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @add_schedule_late_minutes = (
  SELECT IF(COUNT(*) = 0,
    'ALTER TABLE caregiver_schedule ADD COLUMN late_minutes INT DEFAULT 0',
    'SELECT 1')
  FROM information_schema.columns
  WHERE table_schema = DATABASE() AND table_name = 'caregiver_schedule' AND column_name = 'late_minutes'
);
PREPARE stmt FROM @add_schedule_late_minutes;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @add_schedule_sign_out_status = (
  SELECT IF(COUNT(*) = 0,
    'ALTER TABLE caregiver_schedule ADD COLUMN sign_out_status VARCHAR(20) DEFAULT NULL',
    'SELECT 1')
  FROM information_schema.columns
  WHERE table_schema = DATABASE() AND table_name = 'caregiver_schedule' AND column_name = 'sign_out_status'
);
PREPARE stmt FROM @add_schedule_sign_out_status;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @add_schedule_early_leave_minutes = (
  SELECT IF(COUNT(*) = 0,
    'ALTER TABLE caregiver_schedule ADD COLUMN early_leave_minutes INT DEFAULT 0',
    'SELECT 1')
  FROM information_schema.columns
  WHERE table_schema = DATABASE() AND table_name = 'caregiver_schedule' AND column_name = 'early_leave_minutes'
);
PREPARE stmt FROM @add_schedule_early_leave_minutes;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

ALTER TABLE caregiver_task
  MODIFY COLUMN elderly_id BIGINT DEFAULT NULL;

SET @add_task_activity_id = (
  SELECT IF(COUNT(*) = 0,
    'ALTER TABLE caregiver_task ADD COLUMN activity_id BIGINT DEFAULT NULL',
    'SELECT 1')
  FROM information_schema.columns
  WHERE table_schema = DATABASE() AND table_name = 'caregiver_task' AND column_name = 'activity_id'
);
PREPARE stmt FROM @add_task_activity_id;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

CREATE TABLE IF NOT EXISTS caregiver_elderly_assignment (
  id BIGINT NOT NULL AUTO_INCREMENT,
  caregiver_id BIGINT NOT NULL,
  elderly_id BIGINT NOT NULL,
  center_id BIGINT NOT NULL,
  assignment_type VARCHAR(20) NOT NULL DEFAULT 'shift',
  status INT NOT NULL DEFAULT 1,
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  deleted INT NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  UNIQUE KEY uk_caregiver_elderly_type (caregiver_id, elderly_id, assignment_type),
  KEY idx_assignment_caregiver (caregiver_id, status),
  KEY idx_assignment_elderly (elderly_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='护工老人服务关系';
