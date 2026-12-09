-- 由学校授权的数据库运维使用。仅列出学生业务编号与审核依据。
-- 在同一会话将 @retention_months 设置为学校批准的月数，例如 12。
SELECT student_code, graduation_date, guardian_delete_requested_at
FROM student
WHERE guardian_delete_requested_at IS NOT NULL
   OR (@retention_months > 0 AND graduation_date IS NOT NULL
       AND DATE_ADD(graduation_date, INTERVAL @retention_months MONTH) <= CURRENT_DATE())
ORDER BY student_code;
