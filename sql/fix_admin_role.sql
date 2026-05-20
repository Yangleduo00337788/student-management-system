-- ============================================================
-- 修复: 为管理员用户分配 ROLE_ADMIN 角色
-- 初始化脚本中遗漏了 sys_user_role 的插入
-- ============================================================

-- 为 admin 用户分配超级管理员角色 (仅当尚未分配时)
INSERT IGNORE INTO `sys_user_role` (`user_id`, `role_id`)
SELECT u.id, r.id FROM `sys_user` u, `sys_role` r
WHERE u.username = 'admin' AND r.role_code = 'ROLE_ADMIN';

-- 如果有其他管理员用户也需要分配角色，可以执行:
-- INSERT IGNORE INTO `sys_user_role` (`user_id`, `role_id`)
-- SELECT u.id, r.id FROM `sys_user` u, `sys_role` r
-- WHERE u.user_type = 3 AND r.role_code = 'ROLE_ADMIN';
