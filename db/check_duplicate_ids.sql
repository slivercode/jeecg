-- ===================================================================
-- 检查JeecgBoot数据库中的重复ID
-- ===================================================================
-- 用途: 检查sys_permission表中是否存在ID重复
-- 使用方法: mysql -u root -p jeecgboot < check_duplicate_ids.sql
-- ===================================================================

SELECT '========================================' AS '';
SELECT '开始检查数据库中的重复ID...' AS '检查状态';
SELECT '========================================' AS '';

-- -------------------------------------------------------------------
-- 1. 检查sys_permission表中的重复ID
-- -------------------------------------------------------------------
SELECT '1. 检查sys_permission表中的重复ID' AS '检查项';
SELECT '----------------------------------------' AS '';

SELECT 
    id AS '重复的ID',
    COUNT(*) AS '重复次数'
FROM sys_permission
GROUP BY id
HAVING COUNT(*) > 1;

-- 如果没有重复，显示提示
SELECT 
    CASE 
        WHEN (SELECT COUNT(*) FROM (
            SELECT id FROM sys_permission GROUP BY id HAVING COUNT(*) > 1
        ) AS t) = 0 
        THEN '✓ sys_permission表中没有发现重复ID'
        ELSE '✗ sys_permission表中发现重复ID，请查看上面的列表'
    END AS '检查结果';

SELECT '' AS '';

-- -------------------------------------------------------------------
-- 2. 检查项目管理模块将要使用的ID是否已存在
-- -------------------------------------------------------------------
SELECT '2. 检查项目管理模块ID (5009-5025) 是否已被占用' AS '检查项';
SELECT '----------------------------------------' AS '';

SELECT 
    id AS '已占用的ID',
    name AS '菜单名称',
    url AS 'URL',
    parent_id AS '父级ID'
FROM sys_permission
WHERE id IN ('5009', '5010', '5011', '5012', '5013', '5014', '5015', '5016', '5017', 
             '5018', '5019', '5020', '5021', '5022', '5023', '5024', '5025')
ORDER BY id;

-- 如果没有占用，显示提示
SELECT 
    CASE 
        WHEN (SELECT COUNT(*) FROM sys_permission 
              WHERE id IN ('5009', '5010', '5011', '5012', '5013', '5014', '5015', '5016', '5017', 
                           '5018', '5019', '5020', '5021', '5022', '5023', '5024', '5025')) = 0 
        THEN '✓ ID范围 5009-5025 可以安全使用'
        ELSE CONCAT('✗ 发现 ', 
                    (SELECT COUNT(*) FROM sys_permission 
                     WHERE id IN ('5009', '5010', '5011', '5012', '5013', '5014', '5015', '5016', '5017', 
                                  '5018', '5019', '5020', '5021', '5022', '5023', '5024', '5025')),
                    ' 个ID已被占用')
    END AS '检查结果';

SELECT '' AS '';

-- -------------------------------------------------------------------
-- 3. 查看当前数据库中的ID使用情况
-- -------------------------------------------------------------------
SELECT '3. 当前数据库中的菜单ID使用情况' AS '检查项';
SELECT '----------------------------------------' AS '';

SELECT 
    CONCAT(MIN(id), ' - ', MAX(id)) AS 'ID范围',
    COUNT(*) AS '菜单数量',
    parent_id AS '父级菜单ID',
    (SELECT name FROM sys_permission p2 WHERE p2.id = p1.parent_id) AS '父级菜单名称'
FROM sys_permission p1
WHERE parent_id IS NOT NULL
GROUP BY parent_id
ORDER BY MIN(id);

SELECT '' AS '';

-- -------------------------------------------------------------------
-- 4. 显示最大的菜单ID
-- -------------------------------------------------------------------
SELECT '4. 当前数据库中使用的最大菜单ID' AS '检查项';
SELECT '----------------------------------------' AS '';

SELECT 
    MAX(CAST(id AS UNSIGNED)) AS '最大ID值',
    (SELECT name FROM sys_permission WHERE id = (SELECT MAX(id) FROM sys_permission)) AS '对应菜单名称'
FROM sys_permission
WHERE id REGEXP '^[0-9]+$';

SELECT '' AS '';

-- -------------------------------------------------------------------
-- 5. 检查人员管理和工资管理模块的ID
-- -------------------------------------------------------------------
SELECT '5. 检查相关模块的ID使用情况' AS '检查项';
SELECT '----------------------------------------' AS '';

-- 人员管理模块 (预期 4060-4068)
SELECT 
    '人员管理模块' AS '模块名称',
    GROUP_CONCAT(id ORDER BY id) AS '使用的ID'
FROM sys_permission
WHERE id BETWEEN '4060' AND '4068';

-- 工资管理模块 (预期 4070-4099)
SELECT 
    '工资管理模块' AS '模块名称',
    GROUP_CONCAT(id ORDER BY id) AS '使用的ID'
FROM sys_permission
WHERE id BETWEEN '4070' AND '4099';

-- 项目管理模块 (预期 5009-5025)
SELECT 
    '项目管理模块' AS '模块名称',
    GROUP_CONCAT(id ORDER BY id) AS '使用的ID'
FROM sys_permission
WHERE id BETWEEN '5009' AND '5025';

SELECT '' AS '';

-- -------------------------------------------------------------------
-- 6. 建议使用的ID范围
-- -------------------------------------------------------------------
SELECT '6. ID使用建议' AS '检查项';
SELECT '----------------------------------------' AS '';

SELECT 
    '项目管理模块建议使用 5009-5025' AS '建议',
    CASE 
        WHEN (SELECT COUNT(*) FROM sys_permission WHERE id BETWEEN '5009' AND '5025') = 0 
        THEN '当前可用'
        ELSE '部分ID已被占用，请检查'
    END AS '状态';

SELECT '' AS '';

-- -------------------------------------------------------------------
-- 7. 汇总报告
-- -------------------------------------------------------------------
SELECT '========================================' AS '';
SELECT '检查完成！' AS '状态';
SELECT '========================================' AS '';

-- 汇总统计
SELECT 
    '总菜单数量' AS '统计项',
    COUNT(*) AS '数值'
FROM sys_permission
UNION ALL
SELECT 
    '一级菜单数量' AS '统计项',
    COUNT(*) AS '数值'
FROM sys_permission
WHERE parent_id IS NULL
UNION ALL
SELECT 
    '二级菜单数量' AS '统计项',
    COUNT(*) AS '数值'
FROM sys_permission
WHERE menu_type = 1
UNION ALL
SELECT 
    '按钮权限数量' AS '统计项',
    COUNT(*) AS '数值'
FROM sys_permission
WHERE menu_type = 2;

SELECT '' AS '';
SELECT '如果发现ID冲突，请修改 prj_project.sql 中的ID定义' AS '提示';
SELECT '建议使用未被占用的连续ID段' AS '提示';
SELECT '' AS '';




