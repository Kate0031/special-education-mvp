-- 仅由已核实删除请求或确认到期的授权运维执行。
-- 在同一会话设置 @approved_student_code，且每次只处理一名学生。
-- 到期处理还需设置 @retention_months；处理已核实的申请设置 @approved_guardian_request = 1。
SET @eligible_student_id = NULL;
START TRANSACTION;

SELECT id INTO @eligible_student_id
FROM student
WHERE student_code = @approved_student_code AND (
    (@approved_guardian_request = 1 AND guardian_delete_requested_at IS NOT NULL)
    OR (@retention_months > 0 AND graduation_date IS NOT NULL
        AND DATE_ADD(graduation_date, INTERVAL @retention_months MONTH) <= CURRENT_DATE())
)
FOR UPDATE;

-- 课堂记录通过用户与学生绑定表持有外键，先删除课堂记录及其级联的行为记录。
DELETE FROM class_record WHERE student_id = @eligible_student_id;
DELETE FROM student WHERE id = @eligible_student_id;
SELECT ROW_COUNT() AS deleted_students;

COMMIT;
SET @approved_student_code = NULL, @approved_guardian_request = NULL, @eligible_student_id = NULL;
