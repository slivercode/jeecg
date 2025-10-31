-- ===================================================================
-- 验证下拉框数据 - 模拟JDictSelectTag查询
-- ===================================================================

USE jeecgboot;

SELECT '========================================' AS '';
SELECT '验证项目人员管理下拉框数据' AS '检查项';
SELECT '========================================' AS '';

-- -------------------------------------------------------------------
-- 1. 验证项目下拉框数据
-- -------------------------------------------------------------------
SELECT '' AS '';
SELECT '1. 项目下拉框数据（模拟JDictSelectTag查询）' AS '检查项';
SELECT '----------------------------------------' AS '';

-- JDictSelectTag会查询：dictTable="prj_project", dicCode="project_id", dicText="project_name"
-- 模拟查询
SELECT 
    project_id AS 'value（值）',
    project_name AS 'text（显示）',
    project_no AS '项目编号',
    project_status AS '状态'
FROM prj_project 
WHERE del_flag = 0
ORDER BY create_time DESC;

-- 统计
SELECT 
    CONCAT('✅ 找到 ', COUNT(*), ' 个项目可供选择') AS '统计结果'
FROM prj_project 
WHERE del_flag = 0;

-- -------------------------------------------------------------------
-- 2. 验证员工下拉框数据
-- -------------------------------------------------------------------
SELECT '' AS '';
SELECT '2. 员工下拉框数据（模拟JDictSelectTag查询）' AS '检查项';
SELECT '----------------------------------------' AS '';

-- JDictSelectTag会查询：dictTable="hrm_employee", dicCode="employee_id", dicText="staff_name"
-- 模拟查询
SELECT 
    employee_id AS 'value（值）',
    staff_name AS 'text（显示）',
    gender AS '性别',
    status AS '状态'
FROM hrm_employee 
WHERE del_flag = 0
ORDER BY create_time DESC;

-- 统计
SELECT 
    CONCAT('✅ 找到 ', COUNT(*), ' 个员工可供选择') AS '统计结果'
FROM hrm_employee 
WHERE del_flag = 0;

-- -------------------------------------------------------------------
-- 3. 检查必要字段是否存在
-- -------------------------------------------------------------------
SELECT '' AS '';
SELECT '3. 检查表字段完整性' AS '检查项';
SELECT '----------------------------------------' AS '';

-- 检查prj_project表必需字段
SELECT 
    'prj_project' AS '表名',
    CASE 
        WHEN EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = 'jeecgboot' AND TABLE_NAME = 'prj_project' AND COLUMN_NAME = 'project_id') 
        THEN '✅' ELSE '❌' 
    END AS 'project_id',
    CASE 
        WHEN EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = 'jeecgboot' AND TABLE_NAME = 'prj_project' AND COLUMN_NAME = 'project_name') 
        THEN '✅' ELSE '❌' 
    END AS 'project_name',
    CASE 
        WHEN EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = 'jeecgboot' AND TABLE_NAME = 'prj_project' AND COLUMN_NAME = 'del_flag') 
        THEN '✅' ELSE '❌' 
    END AS 'del_flag';

-- 检查hrm_employee表必需字段
SELECT 
    'hrm_employee' AS '表名',
    CASE 
        WHEN EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = 'jeecgboot' AND TABLE_NAME = 'hrm_employee' AND COLUMN_NAME = 'employee_id') 
        THEN '✅' ELSE '❌' 
    END AS 'employee_id',
    CASE 
        WHEN EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = 'jeecgboot' AND TABLE_NAME = 'hrm_employee' AND COLUMN_NAME = 'staff_name') 
        THEN '✅' ELSE '❌' 
    END AS 'staff_name',
    CASE 
        WHEN EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = 'jeecgboot' AND TABLE_NAME = 'hrm_employee' AND COLUMN_NAME = 'del_flag') 
        THEN '✅' ELSE '❌' 
    END AS 'del_flag';

-- -------------------------------------------------------------------
-- 4. 检查是否有del_flag=1的数据（已删除的数据不会显示）
-- -------------------------------------------------------------------
SELECT '' AS '';
SELECT '4. 检查删除标志' AS '检查项';
SELECT '----------------------------------------' AS '';

SELECT 
    '项目表' AS '表名',
    COUNT(*) AS '总记录数',
    SUM(CASE WHEN del_flag = 0 THEN 1 ELSE 0 END) AS '有效记录（del_flag=0）',
    SUM(CASE WHEN del_flag = 1 THEN 1 ELSE 0 END) AS '已删除记录（del_flag=1）'
FROM prj_project
UNION ALL
SELECT 
    '员工表' AS '表名',
    COUNT(*) AS '总记录数',
    SUM(CASE WHEN del_flag = 0 THEN 1 ELSE 0 END) AS '有效记录（del_flag=0）',
    SUM(CASE WHEN del_flag = 1 THEN 1 ELSE 0 END) AS '已删除记录（del_flag=1）'
FROM hrm_employee;

-- -------------------------------------------------------------------
-- 5. 完整的数据示例（前3条）
-- -------------------------------------------------------------------
SELECT '' AS '';
SELECT '5. 项目数据示例（前3条）' AS '检查项';
SELECT '----------------------------------------' AS '';

SELECT 
    project_id,
    project_no,
    project_name,
    project_status,
    project_type,
    del_flag,
    create_time
FROM prj_project 
WHERE del_flag = 0
ORDER BY create_time DESC
LIMIT 3;

SELECT '' AS '';
SELECT '6. 员工数据示例（前3条）' AS '检查项';
SELECT '----------------------------------------' AS '';

SELECT 
    employee_id,
    staff_name,
    gender,
    status,
    del_flag,
    create_time
FROM hrm_employee 
WHERE del_flag = 0
ORDER BY create_time DESC
LIMIT 3;

-- -------------------------------------------------------------------
-- 7. 生成前端调试用的数据格式
-- -------------------------------------------------------------------
SELECT '' AS '';
SELECT '========================================' AS '';
SELECT '前端应该接收到的数据格式：' AS '说明';
SELECT '========================================' AS '';

-- 项目数据（JSON格式示例）
SELECT 
    CONCAT('[',
    GROUP_CONCAT(
        CONCAT('{"value":"', project_id, '","text":"', project_name, '"}')
        SEPARATOR ','
    ),
    ']') AS '项目下拉框数据（JSON格式）'
FROM (
    SELECT project_id, project_name 
    FROM prj_project 
    WHERE del_flag = 0 
    LIMIT 5
) AS t;

-- 员工数据（JSON格式示例）
SELECT 
    CONCAT('[',
    GROUP_CONCAT(
        CONCAT('{"value":"', employee_id, '","text":"', staff_name, '"}')
        SEPARATOR ','
    ),
    ']') AS '员工下拉框数据（JSON格式）'
FROM (
    SELECT employee_id, staff_name 
    FROM hrm_employee 
    WHERE del_flag = 0 
    LIMIT 5
) AS t;

-- -------------------------------------------------------------------
-- 8. 总结
-- -------------------------------------------------------------------
SELECT '' AS '';
SELECT '========================================' AS '';
SELECT '验证完成！' AS '状态';
SELECT '========================================' AS '';

SELECT 
    '如果上面显示有项目和员工数据，' AS '提示1';
SELECT 
    '但前端下拉框仍为空，则可能是：' AS '提示2';
SELECT 
    '1. 后端接口问题（检查浏览器F12 Network）' AS '提示3';
SELECT 
    '2. 权限问题（检查后端日志）' AS '提示4';
SELECT 
    '3. 组件未正确加载（检查浏览器Console）' AS '提示5';
SELECT 
    '4. 后端服务未重启（修改代码后需要重启）' AS '提示6';
SELECT '' AS '';

