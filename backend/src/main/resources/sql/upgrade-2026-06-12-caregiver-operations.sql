-- Existing MySQL databases created before 2026-06-12 can run this upgrade once.

ALTER TABLE elderly
  ADD COLUMN room_number VARCHAR(50) DEFAULT NULL,
  ADD COLUMN bed_number VARCHAR(50) DEFAULT NULL,
  ADD COLUMN care_level VARCHAR(30) DEFAULT NULL;

ALTER TABLE caregiver_schedule
  ADD COLUMN sign_in_status VARCHAR(20) DEFAULT NULL,
  ADD COLUMN late_minutes INT DEFAULT 0,
  ADD COLUMN sign_out_status VARCHAR(20) DEFAULT NULL,
  ADD COLUMN early_leave_minutes INT DEFAULT 0;

ALTER TABLE caregiver_task
  MODIFY COLUMN elderly_id BIGINT DEFAULT NULL,
  ADD COLUMN activity_id BIGINT DEFAULT NULL;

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
