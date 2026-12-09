-- 在已有数据库增加隐私流程字段。已有学生的同意状态保留为未知。
-- 旧脚本可能在字段不全时登记了版本号，因此每次都按实际列结构补齐。
SELECT CONCAT_WS(', ',
    IF(COUNT(CASE WHEN column_name = 'guardian_consent_confirmed_at' THEN 1 END) = 0,
       'ADD COLUMN guardian_consent_confirmed_at DATETIME(3) NULL', NULL),
    IF(COUNT(CASE WHEN column_name = 'guardian_consent_confirmed_by' THEN 1 END) = 0,
       'ADD COLUMN guardian_consent_confirmed_by BIGINT UNSIGNED NULL', NULL),
    IF(COUNT(CASE WHEN column_name = 'guardian_delete_requested_at' THEN 1 END) = 0,
       'ADD COLUMN guardian_delete_requested_at DATETIME(3) NULL', NULL),
    IF(COUNT(CASE WHEN column_name = 'graduation_date' THEN 1 END) = 0,
       'ADD COLUMN graduation_date DATE NULL', NULL)
) INTO @student_privacy_columns
FROM information_schema.columns
WHERE table_schema = DATABASE() AND table_name = 'student';

SET @student_privacy_ddl = IF(@student_privacy_columns = '', 'DO 0',
    CONCAT('ALTER TABLE student ', @student_privacy_columns));
PREPARE student_privacy_ddl FROM @student_privacy_ddl;
EXECUTE student_privacy_ddl;
DEALLOCATE PREPARE student_privacy_ddl;

INSERT IGNORE INTO schema_migration (version)
SELECT '3.4.0' FROM information_schema.columns
WHERE table_schema = DATABASE() AND table_name = 'student'
  AND column_name IN ('guardian_consent_confirmed_at', 'guardian_consent_confirmed_by',
                      'guardian_delete_requested_at', 'graduation_date')
HAVING COUNT(*) = 4;

SET @student_privacy_columns = NULL, @student_privacy_ddl = NULL;
