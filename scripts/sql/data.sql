-- =====================================================
-- Cloud Govern 数据库初始化数据脚本 (Data)
-- =====================================================
-- 用于插入初始化管理员用户、角色和菜单数据
-- =====================================================

USE cloud_govern;

-- -----------------------------------------------------
-- 初始化用户数据
-- -----------------------------------------------------
-- 默认管理员账号：admin / admin123
-- 密码使用 BCrypt 加密，此处为示例哈希值
INSERT INTO `sys_user` (`id`, `username`, `password`, `nickname`, `email`, `phone`, `avatar`, `gender`, `status`) VALUES
(1, 'admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iKTNDp8G3vQMWR.XHGJ.Z5QX.ZQq', '超级管理员', 'admin@cloudgovern.com', '13800138000', NULL, 0, 1),
(2, 'user', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iKTNDp8G3vQMWR.XHGJ.Z5QX.ZQq', '普通用户', 'user@cloudgovern.com', '13800138001', NULL, 0, 1);

-- -----------------------------------------------------
-- 初始化角色数据
-- -----------------------------------------------------
INSERT INTO `sys_role` (`id`, `role_name`, `role_key`, `description`, `status`, `sort`) VALUES
(1, '超级管理员', 'admin', '拥有系统所有权限', 1, 1),
(2, '普通用户', 'user', '普通用户权限', 1, 2),
(3, '访客', 'guest', '只读权限', 1, 3);

-- -----------------------------------------------------
-- 初始化菜单数据
-- -----------------------------------------------------
-- 一级菜单：系统管理
INSERT INTO `sys_menu` (`id`, `parent_id`, `menu_name`, `menu_type`, `path`, `component`, `perms`, `icon`, `sort`, `visible`, `status`) VALUES
(1, 0, '系统管理', 1, '/system', 'Layout', 'system:main', 'Setting', 1, 1, 1);

-- 二级菜单：用户管理
INSERT INTO `sys_menu` (`id`, `parent_id`, `menu_name`, `menu_type`, `path`, `component`, `perms`, `icon`, `sort`, `visible`, `status`) VALUES
(2, 1, '用户管理', 2, '/system/user', 'system/user/index', 'system:user:list', 'User', 1, 1, 1);

-- 按钮：用户查询
INSERT INTO `sys_menu` (`id`, `parent_id`, `menu_name`, `menu_type`, `path`, `component`, `perms`, `icon`, `sort`, `visible`, `status`) VALUES
(3, 2, '用户查询', 3, '', '', 'system:user:query', '', 1, 1, 1);

-- 按钮：用户新增
INSERT INTO `sys_menu` (`id`, `parent_id`, `menu_name`, `menu_type`, `path`, `component`, `perms`, `icon`, `sort`, `visible`, `status`) VALUES
(4, 2, '用户新增', 3, '', '', 'system:user:add', '', 2, 1, 1);

-- 按钮：用户修改
INSERT INTO `sys_menu` (`id`, `parent_id`, `menu_name`, `menu_type`, `path`, `component`, `perms`, `icon`, `sort`, `visible`, `status`) VALUES
(5, 2, '用户修改', 3, '', '', 'system:user:edit', '', 3, 1, 1);

-- 按钮：用户删除
INSERT INTO `sys_menu` (`id`, `parent_id`, `menu_name`, `menu_type`, `path`, `component`, `perms`, `icon`, `sort`, `visible`, `status`) VALUES
(6, 2, '用户删除', 3, '', '', 'system:user:delete', '', 4, 1, 1);

-- 二级菜单：角色管理
INSERT INTO `sys_menu` (`id`, `parent_id`, `menu_name`, `menu_type`, `path`, `component`, `perms`, `icon`, `sort`, `visible`, `status`) VALUES
(7, 1, '角色管理', 2, '/system/role', 'system/role/index', 'system:role:list', 'Team', 2, 1, 1);

-- 按钮：角色查询
INSERT INTO `sys_menu` (`id`, `parent_id`, `menu_name`, `menu_type`, `path`, `component`, `perms`, `icon`, `sort`, `visible`, `status`) VALUES
(8, 7, '角色查询', 3, '', '', 'system:role:query', '', 1, 1, 1);

-- 按钮：角色新增
INSERT INTO `sys_menu` (`id`, `parent_id`, `menu_name`, `menu_type`, `path`, `component`, `perms`, `icon`, `sort`, `visible`, `status`) VALUES
(9, 7, '角色新增', 3, '', '', 'system:role:add', '', 2, 1, 1);

-- 按钮：角色修改
INSERT INTO `sys_menu` (`id`, `parent_id`, `menu_name`, `menu_type`, `path`, `component`, `perms`, `icon`, `sort`, `visible`, `status`) VALUES
(10, 7, '角色修改', 3, '', '', 'system:role:edit', '', 3, 1, 1);

-- 按钮：角色删除
INSERT INTO `sys_menu` (`id`, `parent_id`, `menu_name`, `menu_type`, `path`, `component`, `perms`, `icon`, `sort`, `visible`, `status`) VALUES
(11, 7, '角色删除', 3, '', '', 'system:role:delete', '', 4, 1, 1);

-- 二级菜单：菜单管理
INSERT INTO `sys_menu` (`id`, `parent_id`, `menu_name`, `menu_type`, `path`, `component`, `perms`, `icon`, `sort`, `visible`, `status`) VALUES
(12, 1, '菜单管理', 2, '/system/menu', 'system/menu/index', 'system:menu:list', 'Bars', 3, 1, 1);

-- 按钮：菜单查询
INSERT INTO `sys_menu` (`id`, `parent_id`, `menu_name`, `menu_type`, `path`, `component`, `perms`, `icon`, `sort`, `visible`, `status`) VALUES
(13, 12, '菜单查询', 3, '', '', 'system:menu:query', '', 1, 1, 1);

-- 按钮：菜单新增
INSERT INTO `sys_menu` (`id`, `parent_id`, `menu_name`, `menu_type`, `path`, `component`, `perms`, `icon`, `sort`, `visible`, `status`) VALUES
(14, 12, '菜单新增', 3, '', '', 'system:menu:add', '', 2, 1, 1);

-- 按钮：菜单修改
INSERT INTO `sys_menu` (`id`, `parent_id`, `menu_name`, `menu_type`, `path`, `component`, `perms`, `icon`, `sort`, `visible`, `status`) VALUES
(15, 12, '菜单修改', 3, '', '', 'system:menu:edit', '', 3, 1, 1);

-- 按钮：菜单删除
INSERT INTO `sys_menu` (`id`, `parent_id`, `menu_name`, `menu_type`, `path`, `component`, `perms`, `icon`, `sort`, `visible`, `status`) VALUES
(16, 12, '菜单删除', 3, '', '', 'system:menu:delete', '', 4, 1, 1);

-- 一级菜单：监控中心
INSERT INTO `sys_menu` (`id`, `parent_id`, `menu_name`, `menu_type`, `path`, `component`, `perms`, `icon`, `sort`, `visible`, `status`) VALUES
(17, 0, '监控中心', 1, '/monitor', 'Layout', 'monitor:main', 'Dashboard', 2, 1, 1);

-- 二级菜单：在线用户
INSERT INTO `sys_menu` (`id`, `parent_id`, `menu_name`, `menu_type`, `path`, `component`, `perms`, `icon`, `sort`, `visible`, `status`) VALUES
(18, 17, '在线用户', 2, '/monitor/online', 'monitor/online/index', 'monitor:online:list', 'UsergroupAdd', 1, 1, 1);

-- 二级菜单：登录日志
INSERT INTO `sys_menu` (`id`, `parent_id`, `menu_name`, `menu_type`, `path`, `component`, `perms`, `icon`, `sort`, `visible`, `status`) VALUES
(19, 17, '登录日志', 2, '/monitor/loginlog', 'monitor/loginlog/index', 'monitor:loginlog:list', 'SafetyCertificate', 2, 1, 1);

-- 二级菜单：操作日志
INSERT INTO `sys_menu` (`id`, `parent_id`, `menu_name`, `menu_type`, `path`, `component`, `perms`, `icon`, `sort`, `visible`, `status`) VALUES
(20, 17, '操作日志', 2, '/monitor/operlog', 'monitor/operlog/index', 'monitor:operlog:list', 'FileText', 3, 1, 1);

-- -----------------------------------------------------
-- 初始化用户角色关联
-- -----------------------------------------------------
-- admin 用户拥有 admin 和 user 角色
INSERT INTO `sys_user_role` (`user_id`, `role_id`) VALUES
(1, 1),
(1, 2);

-- user 用户拥有 user 角色
INSERT INTO `sys_user_role` (`user_id`, `role_id`) VALUES
(2, 2);

-- -----------------------------------------------------
-- 初始化角色菜单关联
-- -----------------------------------------------------
-- admin 角色拥有所有菜单权限
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) 
SELECT 1, id FROM sys_menu;

-- user 角色拥有部分菜单权限（不包含菜单管理和删除按钮）
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES
(2, 1), (2, 2), (2, 3), -- 用户管理相关
(2, 7), (2, 8),         -- 角色管理相关（仅查询）
(2, 17), (2, 18), (2, 19), (2, 20); -- 监控中心

-- guest 角色仅有查看权限
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES
(3, 1), (3, 2), (3, 3), -- 用户管理（仅查询）
(3, 7), (3, 8),         -- 角色管理（仅查询）
(3, 17), (3, 18), (3, 19), (3, 20); -- 监控中心
