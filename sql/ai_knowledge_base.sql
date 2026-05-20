-- ============================================================
-- AI 知识库 - 校园知识问答数据
-- ============================================================
USE `student_ai_system`;

CREATE TABLE IF NOT EXISTS `ai_knowledge_base` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '知识ID',
    `title` VARCHAR(200) NOT NULL COMMENT '知识标题',
    `content` TEXT NOT NULL COMMENT '知识内容',
    `category` VARCHAR(50) DEFAULT NULL COMMENT '分类: school/course/rule/guide',
    `tags` VARCHAR(500) DEFAULT NULL COMMENT '标签(逗号分隔)',
    `source` VARCHAR(100) DEFAULT 'system' COMMENT '知识来源',
    `status` TINYINT DEFAULT 1 COMMENT '状态: 0-禁用 1-启用',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`) USING BTREE,
    KEY `idx_category` (`category`) USING BTREE,
    FULLTEXT KEY `ft_content` (`title`, `content`, `tags`)
) ENGINE=InnoDB AUTO_INCREMENT=200000 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='AI知识库';

-- 插入校园知识数据
INSERT INTO `ai_knowledge_base` (`title`, `content`, `category`, `tags`) VALUES
('学校简介', '本校成立于1958年，是一所以工为主、理工结合、多学科协调发展的省属重点大学。学校现有3个校区，占地面积2000余亩，设有16个学院、58个本科专业。', 'school', '学校,简介,概况'),
('学籍管理规定', '学生入学后3个月内进行学籍复查，复查合格者取得学籍。每学期开学时须按时到校办理注册手续，未按时注册者按旷课处理。', 'rule', '学籍,管理规定,注册'),
('课程选修指南', '每学期第1-2周为选课时间，学生需登录教务系统选课。每人每学期选修课程不超过8门，选修课学分不少于培养方案要求。', 'course', '选课,课程,选修'),
('考试管理规定', '课程考核分为考试和考查两种方式。考试课程成绩采用百分制，考查课程成绩采用五级制。期末考试时间安排在学期第18-20周。', 'rule', '考试,考核,成绩'),
('奖学金评定办法', '一等奖学金：学年平均绩点≥3.5，奖励5000元；二等奖学金：学年平均绩点≥3.0，奖励3000元；三等奖学金：学年平均绩点≥2.5，奖励1000元。', 'rule', '奖学金,评定,奖励'),
('转专业管理办法', '学生可在第一学年结束时申请转专业，需满足以下条件：1. 原专业成绩排名前30%；2. 通过转入专业的考核；3. 无违纪处分记录。', 'rule', '转专业,申请,条件'),
('图书馆借阅规则', '学生可借阅图书10册，借期30天；可续借1次，续期15天。逾期归还每天每册收取0.1元滞纳金。', 'rule', '图书馆,借阅,规则'),
('校园卡使用说明', '校园卡可用于食堂消费、图书馆借书、门禁通行等。充值方式：微信充值、支付宝充值、自助充值机。挂失电话：12345678。', 'guide', '校园卡,充值,挂失'),
('请假制度', '学生请假1-3天由辅导员审批，4-7天由学院审批，7天以上由学生处审批。病假需提供医院证明。', 'rule', '请假,审批,制度'),
('宿舍管理规定', '学生宿舍供电时间：6:00-23:30。禁止使用大功率电器。访客需登记并22:00前离开。', 'rule', '宿舍,管理,供电'),
('计算机科学与技术专业介绍', '本专业培养具备计算机科学基础理论、计算机软硬件系统设计与开发能力的高级工程技术人才。核心课程：数据结构、操作系统、计算机网络、数据库原理。', 'course', '计算机,专业,课程'),
('英语四六级考试', 'CET-4和CET-6每年6月和12月各举行一次。报名时间：3月和9月。成绩满分为710分，425分及以上为合格。', 'course', '英语,四六级,考试'),
('毕业生就业指导', '学校每年举办春秋两季大型招聘会。就业指导中心提供简历修改、面试培训、职业规划等服务。地址：学生活动中心2楼。', 'guide', '就业,招聘,指导'),

('AI 成绩预测说明', 'AI成绩预测基于学生历史成绩、出勤率、平时表现等多维数据，利用深度学习模型预测学生期末成绩和挂科风险。预测结果仅供参考，不作为最终评定依据。', 'guide', 'AI,预测,成绩'),
('学习建议生成规则', '根据学生成绩分析报告，AI系统会自动生成个性化的学习建议，包括薄弱知识点识别、学习资源推荐、复习计划建议等。', 'guide', 'AI,学习,建议'),
('评语生成规则', 'AI评语系统根据学生的学业成绩、日常表现、课外活动等多维度数据，综合分析后生成客观、全面的班主任评语。支持学期评语、日常评语等类型。', 'guide', 'AI,评语,生成');
