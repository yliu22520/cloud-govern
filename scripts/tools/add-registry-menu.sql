-- 添加服务治理菜单
-- 注意：在 MySQL 客户端执行前请先执行 SET NAMES utf8mb4;

-- 1. 添加服务治理目录菜单
INSERT INTO `sys_menu` (`parent_id`, `menu_name`, `menu_type`, `path`, `component`, `perms`, `icon`, `sort`) 
VALUES (0, '服务治理', 1, '/registry', NULL, NULL, 'cloud', 2);

-- 获取刚插入的菜单ID
SET @registry_menu_id = LAST_INSERT_ID();

-- 2. 添加服务管理子菜单
INSERT INTO `sys_menu` (`parent_id`, `menu_name`, `menu_type`, `path`, `component`, `perms`, `icon`, `sort`) 
VALUES (@registry_menu_id, '服务管理', 2, '/registry/service', 'registry/service/index', 'registry:service:list', 'server', 1);

-- 3. 给超级管理员角色分配权限
SET @service_menu_id = LAST_INSERT_ID();
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES (1, @registry_menu_id);
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES (1, @service_menu_id);

-- 4. 添加按钮权限
INSERT INTO `sys_menu` (`parent_id`, `menu_name`, `menu_type`, `perms`, `sort`) VALUES
(@service_menu_id, '服务查询', 3, 'registry:service:query', 1),
(@service_menu_id, '实例上线', 3, 'registry:instance:online', 2),
(@service_menu_id, '实例下线', 3, 'registry:instance:offline', 3),
(@service_menu_id, '修改权重', 3, 'registry:instance:weight', 4);

-- 给超级管理员分配按钮权限
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`)
SELECT 1, id FROM `sys_menu` WHERE `parent_id` = @service_menu_id AND `menu_type` = 3;

SELECT '服务治理菜单添加成功' AS message;
