-- Idempotent migration for activity completion feedback fields.

SET @add_activity_summary = (
  SELECT IF(COUNT(*) = 0,
    'ALTER TABLE activity ADD COLUMN summary TEXT DEFAULT NULL',
    'SELECT 1')
  FROM information_schema.columns
  WHERE table_schema = DATABASE() AND table_name = 'activity' AND column_name = 'summary'
);
PREPARE stmt FROM @add_activity_summary;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @add_activity_feedback_images = (
  SELECT IF(COUNT(*) = 0,
    'ALTER TABLE activity ADD COLUMN feedback_images TEXT DEFAULT NULL',
    'SELECT 1')
  FROM information_schema.columns
  WHERE table_schema = DATABASE() AND table_name = 'activity' AND column_name = 'feedback_images'
);
PREPARE stmt FROM @add_activity_feedback_images;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
