-- Existing MySQL databases created before 2026-06-17 can run this upgrade once.

ALTER TABLE activity
  ADD COLUMN summary TEXT DEFAULT NULL,
  ADD COLUMN feedback_images TEXT DEFAULT NULL;
