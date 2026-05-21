-- 操作日志测试数据
INSERT INTO `sys_oper_log`(`user_id`, `username`, `module`, `operation`, `request_method`, `request_url`, `ip`, `duration`, `status`, `create_time`) VALUES
(10000, 'admin', 'Student', '新增', 'POST', '/user/student', '127.0.0.1', 45, 1, '2025-06-20 08:30:00'),
(10000, 'admin', 'Teacher', '编辑', 'PUT', '/user/teacher/10001', '127.0.0.1', 32, 1, '2025-06-20 09:15:00'),
(10000, 'admin', 'Score', '新增', 'POST', '/score', '127.0.0.1', 28, 1, '2025-06-20 10:00:00'),
(10000, 'admin', 'Class', '删除', 'DELETE', '/user/class/5', '127.0.0.1', 15, 1, '2025-06-20 11:30:00'),
(10001, 'zhangwei', 'Score', '新增', 'POST', '/score', '192.168.1.100', 55, 1, '2025-06-21 14:20:00'),
(10001, 'zhangwei', 'Notice', '新增', 'POST', '/user/notice', '192.168.1.100', 20, 1, '2025-06-21 15:00:00');

-- 系统公告测试数据
INSERT INTO `sys_notice`(`title`, `content`, `type`, `priority`, `publisher_id`, `status`, `publish_time`, `target_type`, `deleted`) VALUES
('期末考试安排通知', '本学期期末考试将于2025年7月1日至7月10日进行，请各位同学提前做好复习准备。', 'notice', 1, 10000, 1, '2025-06-15 08:00:00', 'all', 0),
('紧急：系统维护通知', '系统将于6月25日凌晨2:00-6:00进行维护升级，届时将暂停服务。', 'emergency', 2, 10000, 1, '2025-06-18 17:30:00', 'all', 0),
('新学期选课通知', '2025-2026学年第一学期选课将于6月20日开始，请同学们关注选课时间安排。', 'notice', 0, 10001, 1, '2025-06-10 09:00:00', 'student', 0);
