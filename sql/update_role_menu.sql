-- =====================================================
-- 增量脚本：将"挂号管理"从医生角色移除，确保护士拥有
-- 执行日期：2026-05-16
-- =====================================================

USE hospital;

-- 1. 移除医生角色（role_id=2）的"挂号管理"菜单（menu_id=31）
DELETE FROM sys_role_menu WHERE role_id = 2 AND menu_id = 31;

-- 2. 确保护士角色（role_id=3）拥有"挂号管理"菜单（menu_id=31）
INSERT IGNORE INTO sys_role_menu (role_id, menu_id) VALUES (3, 31);

-- 校验
SELECT r.id AS role_id, r.name AS role_name, m.id AS menu_id, m.name AS menu_name
FROM sys_role_menu rm
JOIN sys_role r ON r.id = rm.role_id
JOIN sys_menu m ON m.id = rm.menu_id
WHERE m.id = 31;
