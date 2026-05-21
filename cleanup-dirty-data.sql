-- 清理之前因 deleted=NULL 导致的脏数据
-- 这些记录是之前的 bug 产生的（create 时未设置 deleted=0）
-- 现在已修复代码，但已有脏数据需要手动清理

-- 1. 清理 sys_user 中 deleted=NULL 的记录（已有正常用户的不动）
UPDATE sys_user SET deleted = 0 WHERE deleted IS NULL;

-- 2. 清理 sys_config 中 deleted=NULL 的记录
UPDATE sys_config SET deleted = 0, status = 1 WHERE deleted IS NULL OR deleted = 1;

-- 3. 清理 student_info 中 deleted=NULL 的记录
UPDATE student_info SET deleted = 0 WHERE deleted IS NULL;

-- 4. 清理 teacher_info 中 deleted=NULL 的记录
UPDATE teacher_info SET deleted = 0 WHERE deleted IS NULL;

-- 5. 清理 class_info 中 deleted=NULL 的记录（之前 class create 也未设置 deleted=0）
UPDATE class_info SET deleted = 0 WHERE deleted IS NULL;

-- 6. 清理 course_info 中 deleted=NULL 的记录
UPDATE course_info SET deleted = 0 WHERE deleted IS NULL;

-- 7. sys_message 表缺少 update_time 列（BaseEntity 自动填充需要）
ALTER TABLE sys_message ADD COLUMN update_time datetime DEFAULT NULL COMMENT '更新时间' AFTER create_time;
UPDATE sys_message SET deleted = 0 WHERE deleted IS NULL;

-- 8. ai_chat_record 表（BaseEntity 自动填充需要 update_time）
ALTER TABLE ai_chat_record ADD COLUMN update_time datetime DEFAULT NULL COMMENT '更新时间' AFTER create_time;
