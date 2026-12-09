-- 在已有数据库增加隐私流程字段。已有学生的同意状态保留为未知。
SET @student_privacy_ddl = IF(
  EXISTS (
    SELECT 1 FROM information_schema.columns
    WHERE table_schema = DATABASE() AND table_name = 'student' AND column_name = 'graduation_date'
  ),
  'DO 0',
  'ALTER TABLE student
     ADD COLUMN guardian_consent_confirmed_at DATETIME(3) NULL,
     ADD COLUMN guardian_consent_confirmed_by BIGINT UNSIGNED NULL,
     ADD COLUMN guardian_delete_requested_at DATETIME(3) NULL,
     ADD COLUMN graduation_date DATE NULL'
);
PREPARE student_privacy_ddl FROM @student_privacy_ddl;
EXECUTE student_privacy_ddl;
DEALLOCATE PREPARE student_privacy_ddl;

INSERT IGNORE INTO schema_migration (version) VALUES ('3.4.0');
