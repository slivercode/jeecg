-- 检查项目管理模块的菜单配置

USE jeecgboot;

SELECT '======================================' AS '';
SELECT '检查项目管理模块菜单配置' AS '检查项';
SELECT '======================================' AS '';

-- 查看项目管理的所有菜单
SELECT 
    id AS 'ID',
    parent_id AS '父级ID',
    name AS '菜单名称',
    url AS 'URL路径',
    component AS '组件路径',
    component_name AS '组件名称',
    menu_type AS '类型',
    perms AS '权限标识'
FROM sys_permission 
WHERE id BETWEEN '5009' AND '5025'
ORDER BY id;

SELECT '' AS '';
SELECT '======================================' AS '';
SELECT '对比：人员管理模块菜单配置（参考）' AS '参考项';
SELECT '======================================' AS '';

-- 查看人员管理的菜单配置作为参考
SELECT 
    id AS 'ID',
    parent_id AS '父级ID',
    name AS '菜单名称',
    url AS 'URL路径',
    component AS '组件路径',
    component_name AS '组件名称',
    menu_type AS '类型'
FROM sys_permission 
WHERE name LIKE '%人员%' AND menu_type IN (0, 1)
ORDER BY id
LIMIT 5;




