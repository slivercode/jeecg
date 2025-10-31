-- ===================================================================
-- 检查项目人员管理所需的数据
-- ===================================================================



SELECT '========================================' AS '';
SELECT '检查项目人员管理数据配置' AS '检查项';
SELECT '========================================' AS '';

-- -------------------------------------------------------------------
-- 1. 检查项目数据
-- -------------------------------------------------------------------
SELECT '' AS '';
SELECT '1. 检查项目数据' AS '检查项';
SELECT '----------------------------------------' AS '';

SELECT 
    CASE 
        WHEN COUNT(*) = 0 THEN '❌ 项目表无数据，请先添加项目'
        ELSE CONCAT('✅ 项目表有 ', COUNT(*), ' 条数据')
    END AS '检查结果'
FROM prj_project 
WHERE del_flag = 0;

-- 显示前5条项目数据
SELECT 
    project_id AS '项目ID',
    project_no AS '项目编号',
    project_name AS '项目名称',
    project_status AS '状态',
    project_type AS '类型'
FROM prj_project 
WHERE del_flag = 0
ORDER BY create_time DESC
LIMIT 5;

-- -------------------------------------------------------------------
-- 2. 检查员工数据
-- -------------------------------------------------------------------
SELECT '' AS '';
SELECT '2. 检查员工数据' AS '检查项';
SELECT '----------------------------------------' AS '';

SELECT 
    CASE 
        WHEN COUNT(*) = 0 THEN '❌ 员工表无数据，请先在人员管理中添加员工'
        ELSE CONCAT('✅ 员工表有 ', COUNT(*), ' 条数据')
    END AS '检查结果'
FROM hrm_employee 
WHERE del_flag = 0;

-- 显示前5条员工数据
SELECT 
    e.employee_id AS '员工ID',
    e.staff_name AS '员工姓名',
    d.dept_name AS '部门',
    ei.job_no AS '工号'
FROM hrm_employee e
LEFT JOIN hrm_employed_info ei ON e.employee_id = ei.employee_id AND ei.del_flag = 0
LEFT JOIN hrm_dept d ON ei.org_id = d.dept_id AND d.del_flag = 0
WHERE e.del_flag = 0
ORDER BY e.create_time DESC
LIMIT 5;

-- -------------------------------------------------------------------
-- 3. 检查项目角色字典
-- -------------------------------------------------------------------
SELECT '' AS '';
SELECT '3. 检查项目角色字典' AS '检查项';
SELECT '----------------------------------------' AS '';

SELECT 
    CASE 
        WHEN COUNT(*) = 0 THEN '❌ 项目角色字典未配置'
        ELSE CONCAT('✅ 项目角色字典有 ', COUNT(*), ' 个选项')
    END AS '检查结果'
FROM sys_dict_item 
WHERE dict_id = (SELECT id FROM sys_dict WHERE dict_code = 'project_role_type');

-- 显示角色选项
SELECT 
    item_text AS '角色名称',
    item_value AS '角色代码',
    sort_order AS '排序'
FROM sys_dict_item 
WHERE dict_id = (SELECT id FROM sys_dict WHERE dict_code = 'project_role_type')
ORDER BY sort_order;

-- -------------------------------------------------------------------
-- 4. 检查项目成员数据
-- -------------------------------------------------------------------
SELECT '' AS '';
SELECT '4. 检查项目成员数据' AS '检查项';
SELECT '----------------------------------------' AS '';

SELECT 
    CASE 
        WHEN COUNT(*) = 0 THEN '⚠️  项目成员表无数据（正常，可以开始添加）'
        ELSE CONCAT('✅ 项目成员表有 ', COUNT(*), ' 条数据')
    END AS '检查结果'
FROM prj_project_member 
WHERE del_flag = 0;

-- 显示前5条成员数据
SELECT 
    p.project_name AS '项目名称',
    e.staff_name AS '员工姓名',
    pm.role_type AS '角色',
    pm.join_date AS '加入日期',
    pm.work_ratio AS '工作占比(%)',
    pm.member_status AS '状态'
FROM prj_project_member pm
LEFT JOIN prj_project p ON pm.project_id = p.project_id
LEFT JOIN hrm_employee e ON pm.employee_id = e.employee_id
WHERE pm.del_flag = 0
ORDER BY pm.create_time DESC
LIMIT 5;

-- -------------------------------------------------------------------
-- 5. 检查视图是否可用
-- -------------------------------------------------------------------
SELECT '' AS '';
SELECT '5. 检查项目人员视图' AS '检查项';
SELECT '----------------------------------------' AS '';

SELECT 
    CASE 
        WHEN COUNT(*) > 0 THEN '✅ 视图存在且可查询'
        ELSE '❌ 视图不存在或无数据'
    END AS '检查结果'
FROM INFORMATION_SCHEMA.VIEWS
WHERE TABLE_SCHEMA = 'jeecgboot'
  AND TABLE_NAME = 'v_project_member_info';

-- 测试视图查询
SELECT 
    project_name AS '项目名称',
    staff_name AS '员工姓名',
    dept_name AS '部门',
    role_type AS '角色'
FROM v_project_member_info
LIMIT 3;

-- -------------------------------------------------------------------
-- 6. 检查字段名是否正确
-- -------------------------------------------------------------------
SELECT '' AS '';
SELECT '6. 检查关键字段' AS '检查项';
SELECT '----------------------------------------' AS '';

-- 检查prj_project表的project_name字段
SELECT 
    CASE 
        WHEN COUNT(*) > 0 THEN '✅ prj_project.project_name 字段存在'
        ELSE '❌ prj_project.project_name 字段不存在'
    END AS '检查结果'
FROM INFORMATION_SCHEMA.COLUMNS
WHERE TABLE_SCHEMA = 'jeecgboot'
  AND TABLE_NAME = 'prj_project'
  AND COLUMN_NAME = 'project_name';

-- 检查hrm_employee表的staff_name字段
SELECT 
    CASE 
        WHEN COUNT(*) > 0 THEN '✅ hrm_employee.staff_name 字段存在'
        ELSE '❌ hrm_employee.staff_name 字段不存在'
    END AS '检查结果'
FROM INFORMATION_SCHEMA.COLUMNS
WHERE TABLE_SCHEMA = 'jeecgboot'
  AND TABLE_NAME = 'hrm_employee'
  AND COLUMN_NAME = 'staff_name';

-- -------------------------------------------------------------------
-- 7. 生成测试数据（如果需要）
-- -------------------------------------------------------------------
SELECT '' AS '';
SELECT '========================================' AS '';
SELECT '如果项目或员工表无数据，请执行以下操作：' AS '提示';
SELECT '========================================' AS '';
SELECT '1. 项目无数据 → 在项目列表中添加测试项目' AS '';
SELECT '2. 员工无数据 → 在人员管理中添加测试员工' AS '';
SELECT '3. 然后在项目人员管理中添加成员关系' AS '';
SELECT '' AS '';

-- 显示添加测试项目的SQL（如果需要）
SELECT 
    CASE 
        WHEN (SELECT COUNT(*) FROM prj_project WHERE del_flag = 0) = 0 
        THEN 'INSERT INTO prj_project (project_id, project_no, project_name, project_status, create_time) VALUES (REPLACE(UUID(), ''-'', ''''), ''TEST001'', ''测试项目'', ''20'', NOW());'
        ELSE '项目表已有数据，无需添加测试数据'
    END AS '添加测试项目SQL';

-- -------------------------------------------------------------------
-- 8. 汇总检查结果
-- -------------------------------------------------------------------
SELECT '' AS '';
SELECT '========================================' AS '';
SELECT '检查完成！' AS '状态';
SELECT '========================================' AS '';

SELECT 
    '项目数据' AS '检查项',
    CASE WHEN (SELECT COUNT(*) FROM prj_project WHERE del_flag = 0) > 0 THEN '✅ 正常' ELSE '❌ 缺失' END AS '状态',
    CONCAT((SELECT COUNT(*) FROM prj_project WHERE del_flag = 0), ' 条') AS '数据量'
UNION ALL
SELECT 
    '员工数据' AS '检查项',
    CASE WHEN (SELECT COUNT(*) FROM hrm_employee WHERE del_flag = 0) > 0 THEN '✅ 正常' ELSE '❌ 缺失' END AS '状态',
    CONCAT((SELECT COUNT(*) FROM hrm_employee WHERE del_flag = 0), ' 条') AS '数据量'
UNION ALL
SELECT 
    '项目角色字典' AS '检查项',
    CASE WHEN (SELECT COUNT(*) FROM sys_dict WHERE dict_code = 'project_role_type') > 0 THEN '✅ 正常' ELSE '❌ 缺失' END AS '状态',
    CONCAT((SELECT COUNT(*) FROM sys_dict_item WHERE dict_id = (SELECT id FROM sys_dict WHERE dict_code = 'project_role_type')), ' 个选项') AS '数据量'
UNION ALL
SELECT 
    '项目成员数据' AS '检查项',
    '⚠️  可选' AS '状态',
    CONCAT((SELECT COUNT(*) FROM prj_project_member WHERE del_flag = 0), ' 条') AS '数据量'
UNION ALL
SELECT 
    '项目人员视图' AS '检查项',
    CASE WHEN (SELECT COUNT(*) FROM INFORMATION_SCHEMA.VIEWS WHERE TABLE_SCHEMA = 'jeecgboot' AND TABLE_NAME = 'v_project_member_info') > 0 THEN '✅ 存在' ELSE '❌ 缺失' END AS '状态',
    '-' AS '数据量';

SELECT '' AS '';

