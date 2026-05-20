-- ============================================================
-- AI 智慧学生管理系统 - 数据库初始化脚本
-- 数据库: student_ai_system
-- 版本: 1.0.0
-- ============================================================

CREATE DATABASE IF NOT EXISTS `student_ai_system`
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE `student_ai_system`;

-- ============================================================
-- 1. 系统用户表 (包含学生、教师、管理员所有账号)
-- ============================================================
CREATE TABLE `sys_user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `password` VARCHAR(255) NOT NULL COMMENT '密码(BCrypt加密)',
    `real_name` VARCHAR(50) NOT NULL COMMENT '真实姓名',
    `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    `avatar` VARCHAR(500) DEFAULT NULL COMMENT '头像URL',
    `gender` TINYINT DEFAULT 0 COMMENT '性别: 0-未知 1-男 2-女',
    `user_type` TINYINT NOT NULL COMMENT '用户类型: 1-学生 2-教师 3-管理员',
    `status` TINYINT DEFAULT 1 COMMENT '状态: 0-禁用 1-启用',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除: 0-未删除 1-已删除',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`) USING BTREE,
    UNIQUE KEY `uk_username` (`username`) USING BTREE,
    KEY `idx_user_type` (`user_type`) USING BTREE,
    KEY `idx_status` (`status`) USING BTREE,
    KEY `idx_phone` (`phone`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=10000 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统用户表';

-- ============================================================
-- 2. 学生信息表
-- ============================================================
CREATE TABLE `student_info` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `student_no` VARCHAR(30) NOT NULL COMMENT '学号',
    `class_id` BIGINT DEFAULT NULL COMMENT '班级ID',
    `grade` VARCHAR(20) DEFAULT NULL COMMENT '年级',
    `major` VARCHAR(100) DEFAULT NULL COMMENT '专业',
    `enrollment_year` INT DEFAULT NULL COMMENT '入学年份',
    `id_card` VARCHAR(18) DEFAULT NULL COMMENT '身份证号',
    `birth_date` DATE DEFAULT NULL COMMENT '出生日期',
    `address` VARCHAR(200) DEFAULT NULL COMMENT '家庭住址',
    `parent_name` VARCHAR(50) DEFAULT NULL COMMENT '家长姓名',
    `parent_phone` VARCHAR(20) DEFAULT NULL COMMENT '家长电话',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`) USING BTREE,
    UNIQUE KEY `uk_student_no` (`student_no`) USING BTREE,
    UNIQUE KEY `uk_user_id` (`user_id`) USING BTREE,
    KEY `idx_class_id` (`class_id`) USING BTREE,
    KEY `idx_grade` (`grade`) USING BTREE,
    KEY `idx_major` (`major`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=20000 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='学生信息表';

-- ============================================================
-- 3. 教师信息表
-- ============================================================
CREATE TABLE `teacher_info` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `teacher_no` VARCHAR(30) NOT NULL COMMENT '教师工号',
    `department` VARCHAR(100) DEFAULT NULL COMMENT '所属院系',
    `title` VARCHAR(50) DEFAULT NULL COMMENT '职称: 教授/副教授/讲师/助教',
    `degree` VARCHAR(50) DEFAULT NULL COMMENT '学历: 博士/硕士/本科',
    `specialty` VARCHAR(200) DEFAULT NULL COMMENT '专业特长',
    `entry_date` DATE DEFAULT NULL COMMENT '入职日期',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`) USING BTREE,
    UNIQUE KEY `uk_teacher_no` (`teacher_no`) USING BTREE,
    UNIQUE KEY `uk_user_id` (`user_id`) USING BTREE,
    KEY `idx_department` (`department`) USING BTREE,
    KEY `idx_title` (`title`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=30000 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='教师信息表';

-- ============================================================
-- 4. 班级表
-- ============================================================
CREATE TABLE `class_info` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '班级ID',
    `class_name` VARCHAR(50) NOT NULL COMMENT '班级名称',
    `grade` VARCHAR(20) NOT NULL COMMENT '年级',
    `major` VARCHAR(100) NOT NULL COMMENT '专业',
    `department` VARCHAR(100) DEFAULT NULL COMMENT '院系',
    `head_teacher_id` BIGINT DEFAULT NULL COMMENT '班主任ID(教师用户ID)',
    `monitor_id` BIGINT DEFAULT NULL COMMENT '班长ID(学生用户ID)',
    `student_count` INT DEFAULT 0 COMMENT '学生人数',
    `max_student` INT DEFAULT 60 COMMENT '最大学生数',
    `status` TINYINT DEFAULT 1 COMMENT '状态: 0-毕业 1-在读',
    `enrollment_year` INT DEFAULT NULL COMMENT '入学年份',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`) USING BTREE,
    UNIQUE KEY `uk_class_name_grade` (`class_name`, `grade`) USING BTREE,
    KEY `idx_grade` (`grade`) USING BTREE,
    KEY `idx_major` (`major`) USING BTREE,
    KEY `idx_head_teacher` (`head_teacher_id`) USING BTREE,
    KEY `idx_department` (`department`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=40000 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='班级信息表';

-- ============================================================
-- 5. 课程分类表
-- ============================================================
CREATE TABLE `course_category` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '分类ID',
    `name` VARCHAR(50) NOT NULL COMMENT '分类名称',
    `parent_id` BIGINT DEFAULT 0 COMMENT '父分类ID',
    `sort_order` INT DEFAULT 0 COMMENT '排序',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`) USING BTREE,
    KEY `idx_parent_id` (`parent_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=50000 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='课程分类表';

-- ============================================================
-- 6. 课程表
-- ============================================================
CREATE TABLE `course_info` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '课程ID',
    `course_name` VARCHAR(100) NOT NULL COMMENT '课程名称',
    `course_code` VARCHAR(30) NOT NULL COMMENT '课程编号',
    `category_id` BIGINT DEFAULT NULL COMMENT '课程分类ID',
    `teacher_id` BIGINT NOT NULL COMMENT '授课教师ID',
    `credit` DECIMAL(3,1) DEFAULT 3.0 COMMENT '学分',
    `total_hours` INT DEFAULT 48 COMMENT '总课时',
    `max_student` INT DEFAULT 100 COMMENT '最大选课人数',
    `selected_count` INT DEFAULT 0 COMMENT '已选人数',
    `semester` VARCHAR(20) NOT NULL COMMENT '学期, 如: 2025-第1学期',
    `week_day` TINYINT DEFAULT NULL COMMENT '星期: 1-7',
    `start_section` INT DEFAULT NULL COMMENT '开始节次',
    `end_section` INT DEFAULT NULL COMMENT '结束节次',
    `classroom` VARCHAR(50) DEFAULT NULL COMMENT '上课教室',
    `status` TINYINT DEFAULT 0 COMMENT '状态: 0-未发布 1-选课中 2-授课中 3-已结课',
    `exam_type` TINYINT DEFAULT 0 COMMENT '考核方式: 0-考试 1-考查',
    `description` TEXT DEFAULT NULL COMMENT '课程描述',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`) USING BTREE,
    UNIQUE KEY `uk_course_code` (`course_code`) USING BTREE,
    KEY `idx_category_id` (`category_id`) USING BTREE,
    KEY `idx_teacher_id` (`teacher_id`) USING BTREE,
    KEY `idx_semester` (`semester`) USING BTREE,
    KEY `idx_status` (`status`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=60000 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='课程信息表';

-- ============================================================
-- 7. 选课记录表
-- ============================================================
CREATE TABLE `course_selection` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `course_id` BIGINT NOT NULL COMMENT '课程ID',
    `student_id` BIGINT NOT NULL COMMENT '学生ID',
    `status` TINYINT DEFAULT 0 COMMENT '状态: 0-已选 1-已退选 2-已完成',
    `score` DECIMAL(5,2) DEFAULT NULL COMMENT '成绩',
    `grade_point` DECIMAL(3,1) DEFAULT NULL COMMENT '绩点',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '选课时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`) USING BTREE,
    UNIQUE KEY `uk_course_student` (`course_id`, `student_id`) USING BTREE,
    KEY `idx_student_id` (`student_id`) USING BTREE,
    KEY `idx_status` (`status`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=70000 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='选课记录表';

-- ============================================================
-- 8. 成绩表
-- ============================================================
CREATE TABLE `score_info` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '成绩ID',
    `selection_id` BIGINT NOT NULL COMMENT '选课记录ID',
    `course_id` BIGINT NOT NULL COMMENT '课程ID',
    `student_id` BIGINT NOT NULL COMMENT '学生ID',
    `teacher_id` BIGINT NOT NULL COMMENT '录入教师ID',
    `usual_score` DECIMAL(5,2) DEFAULT NULL COMMENT '平时成绩',
    `midterm_score` DECIMAL(5,2) DEFAULT NULL COMMENT '期中成绩',
    `final_score` DECIMAL(5,2) DEFAULT NULL COMMENT '期末成绩',
    `total_score` DECIMAL(5,2) DEFAULT NULL COMMENT '总评成绩',
    `grade_point` DECIMAL(3,1) DEFAULT NULL COMMENT '绩点',
    `grade_level` VARCHAR(10) DEFAULT NULL COMMENT '等级: A/B/C/D/F',
    `ranking` INT DEFAULT NULL COMMENT '班级排名',
    `comment` VARCHAR(500) DEFAULT NULL COMMENT '教师评语',
    `exam_date` DATE DEFAULT NULL COMMENT '考试日期',
    `status` TINYINT DEFAULT 0 COMMENT '状态: 0-未发布 1-已发布 2-已确认',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`) USING BTREE,
    UNIQUE KEY `uk_selection` (`selection_id`) USING BTREE,
    KEY `idx_course_id` (`course_id`) USING BTREE,
    KEY `idx_student_id` (`student_id`) USING BTREE,
    KEY `idx_teacher_id` (`teacher_id`) USING BTREE,
    KEY `idx_total_score` (`total_score`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=80000 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='成绩信息表';

-- ============================================================
-- 9. 角色表
-- ============================================================
CREATE TABLE `sys_role` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '角色ID',
    `role_name` VARCHAR(50) NOT NULL COMMENT '角色名称',
    `role_code` VARCHAR(50) NOT NULL COMMENT '角色编码',
    `description` VARCHAR(200) DEFAULT NULL COMMENT '角色描述',
    `status` TINYINT DEFAULT 1 COMMENT '状态: 0-禁用 1-启用',
    `sort_order` INT DEFAULT 0 COMMENT '排序',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`) USING BTREE,
    UNIQUE KEY `uk_role_code` (`role_code`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=90000 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色表';

-- ============================================================
-- 10. 权限表
-- ============================================================
CREATE TABLE `sys_permission` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '权限ID',
    `name` VARCHAR(50) NOT NULL COMMENT '权限名称',
    `permission` VARCHAR(100) NOT NULL COMMENT '权限标识: system:user:list',
    `type` TINYINT NOT NULL COMMENT '类型: 1-目录 2-菜单 3-按钮',
    `parent_id` BIGINT DEFAULT 0 COMMENT '父权限ID',
    `path` VARCHAR(200) DEFAULT NULL COMMENT '路由路径',
    `component` VARCHAR(200) DEFAULT NULL COMMENT '组件路径',
    `icon` VARCHAR(50) DEFAULT NULL COMMENT '图标',
    `sort_order` INT DEFAULT 0 COMMENT '排序',
    `visible` TINYINT DEFAULT 1 COMMENT '是否可见: 0-隐藏 1-显示',
    `status` TINYINT DEFAULT 1 COMMENT '状态: 0-禁用 1-启用',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`) USING BTREE,
    UNIQUE KEY `uk_permission` (`permission`) USING BTREE,
    KEY `idx_parent_id` (`parent_id`) USING BTREE,
    KEY `idx_type` (`type`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=100000 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='权限表';

-- ============================================================
-- 11. 角色-权限关联表
-- ============================================================
CREATE TABLE `sys_role_permission` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `role_id` BIGINT NOT NULL COMMENT '角色ID',
    `permission_id` BIGINT NOT NULL COMMENT '权限ID',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`) USING BTREE,
    UNIQUE KEY `uk_role_permission` (`role_id`, `permission_id`) USING BTREE,
    KEY `idx_permission_id` (`permission_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=110000 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色权限关联表';

-- ============================================================
-- 12. 用户-角色关联表
-- ============================================================
CREATE TABLE `sys_user_role` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `role_id` BIGINT NOT NULL COMMENT '角色ID',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`) USING BTREE,
    UNIQUE KEY `uk_user_role` (`user_id`, `role_id`) USING BTREE,
    KEY `idx_role_id` (`role_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=120000 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户角色关联表';

-- ============================================================
-- 13. AI 对话记录表
-- ============================================================
CREATE TABLE `ai_chat_record` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '记录ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `session_id` VARCHAR(64) NOT NULL COMMENT '会话ID',
    `role` VARCHAR(20) NOT NULL COMMENT '角色: user/assistant/system',
    `content` TEXT NOT NULL COMMENT '消息内容',
    `message_type` VARCHAR(30) DEFAULT 'text' COMMENT '消息类型: text/analysis/prediction/comment',
    `tokens` INT DEFAULT 0 COMMENT 'Token消耗数',
    `model_name` VARCHAR(50) DEFAULT NULL COMMENT '模型名称',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`) USING BTREE,
    KEY `idx_user_id` (`user_id`) USING BTREE,
    KEY `idx_session_id` (`session_id`) USING BTREE,
    KEY `idx_create_time` (`create_time`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=130000 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='AI对话记录表';

-- ============================================================
-- 14. AI 成绩预测记录表
-- ============================================================
CREATE TABLE `ai_score_prediction` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '预测ID',
    `student_id` BIGINT NOT NULL COMMENT '学生ID',
    `course_id` BIGINT NOT NULL COMMENT '课程ID',
    `predicted_score` DECIMAL(5,2) DEFAULT NULL COMMENT '预测成绩',
    `risk_level` VARCHAR(20) DEFAULT NULL COMMENT '风险等级: low/medium/high',
    `risk_reason` VARCHAR(500) DEFAULT NULL COMMENT '风险原因',
    `confidence` DECIMAL(5,2) DEFAULT NULL COMMENT '置信度',
    `suggestion` TEXT DEFAULT NULL COMMENT '学习建议',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`) USING BTREE,
    KEY `idx_student_id` (`student_id`) USING BTREE,
    KEY `idx_course_id` (`course_id`) USING BTREE,
    KEY `idx_risk_level` (`risk_level`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=140000 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='AI成绩预测记录表';

-- ============================================================
-- 15. AI 评语记录表
-- ============================================================
CREATE TABLE `ai_comment_record` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '评语ID',
    `student_id` BIGINT NOT NULL COMMENT '学生ID',
    `teacher_id` BIGINT DEFAULT NULL COMMENT '教师ID',
    `comment_type` VARCHAR(30) NOT NULL COMMENT '评语类型: semester/usual/teacher',
    `ai_comment` TEXT NOT NULL COMMENT 'AI生成的评语',
    `teacher_comment` TEXT DEFAULT NULL COMMENT '教师修改后的评语',
    `status` TINYINT DEFAULT 0 COMMENT '状态: 0-待确认 1-已确认 2-已发布',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`) USING BTREE,
    KEY `idx_student_id` (`student_id`) USING BTREE,
    KEY `idx_teacher_id` (`teacher_id`) USING BTREE,
    KEY `idx_comment_type` (`comment_type`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=150000 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='AI评语记录表';

-- ============================================================
-- 16. 文件表
-- ============================================================
CREATE TABLE `sys_file` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '文件ID',
    `file_name` VARCHAR(255) NOT NULL COMMENT '原始文件名',
    `file_key` VARCHAR(255) NOT NULL COMMENT '存储文件名',
    `file_url` VARCHAR(500) NOT NULL COMMENT '文件URL',
    `file_size` BIGINT DEFAULT 0 COMMENT '文件大小(字节)',
    `file_type` VARCHAR(50) DEFAULT NULL COMMENT '文件类型: image/video/document/excel',
    `mime_type` VARCHAR(100) DEFAULT NULL COMMENT 'MIME类型',
    `bucket_name` VARCHAR(50) DEFAULT 'student-files' COMMENT 'MinIO桶名称',
    `upload_by` BIGINT DEFAULT NULL COMMENT '上传人用户ID',
    `business_type` VARCHAR(50) DEFAULT NULL COMMENT '业务类型: avatar/excel/other',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`) USING BTREE,
    KEY `idx_upload_by` (`upload_by`) USING BTREE,
    KEY `idx_business_type` (`business_type`) USING BTREE,
    KEY `idx_file_type` (`file_type`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=160000 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文件表';

-- ============================================================
-- 17. 系统公告表
-- ============================================================
CREATE TABLE `sys_notice` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '公告ID',
    `title` VARCHAR(200) NOT NULL COMMENT '公告标题',
    `content` TEXT NOT NULL COMMENT '公告内容',
    `type` VARCHAR(20) DEFAULT 'notice' COMMENT '类型: notice/emergency',
    `priority` TINYINT DEFAULT 0 COMMENT '优先级: 0-普通 1-重要 2-紧急',
    `publisher_id` BIGINT NOT NULL COMMENT '发布人ID',
    `status` TINYINT DEFAULT 0 COMMENT '状态: 0-草稿 1-已发布 2-已撤回',
    `publish_time` DATETIME DEFAULT NULL COMMENT '发布时间',
    `target_type` VARCHAR(20) DEFAULT 'all' COMMENT '推送范围: all/student/teacher',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`) USING BTREE,
    KEY `idx_status` (`status`) USING BTREE,
    KEY `idx_type` (`type`) USING BTREE,
    KEY `idx_publish_time` (`publish_time`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=170000 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统公告表';

-- ============================================================
-- 18. 系统操作日志表
-- ============================================================
CREATE TABLE `sys_oper_log` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '日志ID',
    `user_id` BIGINT DEFAULT NULL COMMENT '用户ID',
    `username` VARCHAR(50) DEFAULT NULL COMMENT '用户名',
    `module` VARCHAR(50) DEFAULT NULL COMMENT '操作模块',
    `operation` VARCHAR(100) DEFAULT NULL COMMENT '操作描述',
    `request_method` VARCHAR(10) DEFAULT NULL COMMENT '请求方式',
    `request_url` VARCHAR(500) DEFAULT NULL COMMENT '请求URL',
    `request_params` TEXT DEFAULT NULL COMMENT '请求参数',
    `response_data` TEXT DEFAULT NULL COMMENT '响应数据',
    `ip` VARCHAR(50) DEFAULT NULL COMMENT 'IP地址',
    `duration` BIGINT DEFAULT 0 COMMENT '执行时长(毫秒)',
    `status` TINYINT DEFAULT 1 COMMENT '状态: 0-失败 1-成功',
    `error_msg` TEXT DEFAULT NULL COMMENT '错误信息',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`) USING BTREE,
    KEY `idx_user_id` (`user_id`) USING BTREE,
    KEY `idx_module` (`module`) USING BTREE,
    KEY `idx_create_time` (`create_time`) USING BTREE,
    KEY `idx_status` (`status`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=180000 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统操作日志表';

-- ============================================================
-- 19. 系统配置表
-- ============================================================
CREATE TABLE `sys_config` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '配置ID',
    `config_key` VARCHAR(100) NOT NULL COMMENT '配置键',
    `config_value` TEXT DEFAULT NULL COMMENT '配置值',
    `config_group` VARCHAR(50) DEFAULT 'system' COMMENT '配置分组',
    `description` VARCHAR(200) DEFAULT NULL COMMENT '配置描述',
    `status` TINYINT DEFAULT 1 COMMENT '状态: 0-禁用 1-启用',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`) USING BTREE,
    UNIQUE KEY `uk_config_key` (`config_key`) USING BTREE,
    KEY `idx_config_group` (`config_group`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=190000 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统配置表';

INSERT INTO `sys_config`(`config_key`, `config_value`, `config_group`, `description`) VALUES
('siteName', 'AI 智慧学生管理系统', 'system', '系统名称'),
('logo', '', 'system', '系统LOGO'),
('aiProvider', 'DeepSeek', 'ai', 'AI 提供商'),
('aiModel', 'deepseek-chat', 'ai', 'AI 模型'),
('enableRegistration', 'true', 'system', '是否开放注册'),
('enableAiChat', 'true', 'ai', '是否启用 AI 对话'),
('enableRiskWarning', 'true', 'risk', '是否启用风险预警'),
('sessionTimeout', '1800', 'system', '会话超时时间(秒)'),
('maxUploadSize', '100', 'system', '最大上传大小(MB)');

-- ============================================================
-- 20. 消息记录表
-- ============================================================
CREATE TABLE `sys_message` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '消息ID',
    `sender_id` BIGINT DEFAULT NULL COMMENT '发送人ID',
    `receiver_id` BIGINT NOT NULL COMMENT '接收人ID',
    `title` VARCHAR(200) DEFAULT NULL COMMENT '消息标题',
    `content` TEXT DEFAULT NULL COMMENT '消息内容',
    `message_type` VARCHAR(20) NOT NULL COMMENT '消息类型: system/notice/warning/email',
    `is_read` TINYINT DEFAULT 0 COMMENT '是否已读: 0-未读 1-已读',
    `read_time` DATETIME DEFAULT NULL COMMENT '读取时间',
    `biz_id` BIGINT DEFAULT NULL COMMENT '业务ID',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`) USING BTREE,
    KEY `idx_sender_id` (`sender_id`) USING BTREE,
    KEY `idx_receiver_id` (`receiver_id`) USING BTREE,
    KEY `idx_is_read` (`is_read`) USING BTREE,
    KEY `idx_message_type` (`message_type`) USING BTREE,
    KEY `idx_create_time` (`create_time`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=200000 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='消息记录表';

-- ============================================================
-- 初始化基础数据
-- ============================================================

-- 插入默认角色
INSERT INTO `sys_role` (`role_name`, `role_code`, `description`, `sort_order`) VALUES
('超级管理员', 'ROLE_ADMIN', '系统超级管理员', 1),
('教师', 'ROLE_TEACHER', '教师角色', 2),
('学生', 'ROLE_STUDENT', '学生角色', 3);

-- 插入默认管理员 (密码: admin123)
INSERT INTO `sys_user` (`username`, `password`, `real_name`, `user_type`, `status`) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '系统管理员', 3, 1);

-- 为管理员分配角色
INSERT INTO `sys_user_role` (`user_id`, `role_id`)
SELECT u.id, r.id FROM `sys_user` u, `sys_role` r
WHERE u.username = 'admin' AND r.role_code = 'ROLE_ADMIN';
