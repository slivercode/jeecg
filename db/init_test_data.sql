-- ===================================================================
-- 初始化测试数据 - 项目和员工
-- ===================================================================
-- 用途：为项目人员管理提供基础测试数据
-- 版本：v1.0
-- 日期：2025-10-29
-- ===================================================================

USE jeecgboot;

-- -------------------------------------------------------------------
-- 1. 检查并添加测试项目
-- -------------------------------------------------------------------
SELECT '========================================' AS '';
SELECT '开始初始化测试数据...' AS '状态';
SELECT '========================================' AS '';

SELECT '' AS '';
SELECT '1. 检查项目数据' AS '步骤';
SELECT '----------------------------------------' AS '';

-- 检查项目表是否有数据
SET @project_count = (SELECT COUNT(*) FROM prj_project WHERE del_flag = 0);

SELECT 
    CASE 
        WHEN @project_count = 0 THEN '⚠️  项目表无数据，将添加测试数据'
        ELSE CONCAT('✅ 项目表已有 ', @project_count, ' 条数据')
    END AS '检查结果';

-- 如果项目表无数据，添加测试项目
INSERT INTO prj_project (
    project_id, 
    project_no, 
    project_name, 
    project_status, 
    project_type,
    project_manager,
    start_date,
    project_desc,
    create_by,
    create_time,
    del_flag
)
SELECT 
    REPLACE(UUID(), '-', ''),
    'PRJ001',
    '测试项目-ERP系统开发',
    '20',
    'DEV',
    NULL,
    '2025-01-01',
    '企业资源规划系统开发项目',
    'admin',
    NOW(),
    0
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM prj_project WHERE project_no = 'PRJ001' AND del_flag = 0
);

INSERT INTO prj_project (
    project_id, 
    project_no, 
    project_name, 
    project_status, 
    project_type,
    start_date,
    project_desc,
    create_by,
    create_time,
    del_flag
)
SELECT 
    REPLACE(UUID(), '-', ''),
    'PRJ002',
    '测试项目-移动APP开发',
    '20',
    'DEV',
    '2025-02-01',
    '移动应用开发项目',
    'admin',
    NOW(),
    0
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM prj_project WHERE project_no = 'PRJ002' AND del_flag = 0
);

INSERT INTO prj_project (
    project_id, 
    project_no, 
    project_name, 
    project_status, 
    project_type,
    start_date,
    project_desc,
    create_by,
    create_time,
    del_flag
)
SELECT 
    REPLACE(UUID(), '-', ''),
    'PRJ003',
    '测试项目-数据分析平台',
    '20',
    'PROD',
    '2025-03-01',
    '大数据分析平台项目',
    'admin',
    NOW(),
    0
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM prj_project WHERE project_no = 'PRJ003' AND del_flag = 0
);

-- 显示添加的项目
SELECT 
    project_no AS '项目编号',
    project_name AS '项目名称',
    project_status AS '状态',
    project_type AS '类型'
FROM prj_project 
WHERE del_flag = 0
ORDER BY create_time DESC
LIMIT 5;

-- -------------------------------------------------------------------
-- 2. 检查并添加测试员工（如果员工表为空）
-- -------------------------------------------------------------------
SELECT '' AS '';
SELECT '2. 检查员工数据' AS '步骤';
SELECT '----------------------------------------' AS '';

-- 检查员工表是否有数据
SET @employee_count = (SELECT COUNT(*) FROM hrm_employee WHERE del_flag = 0);

SELECT 
    CASE 
        WHEN @employee_count = 0 THEN '⚠️  员工表无数据，将添加测试数据'
        ELSE CONCAT('✅ 员工表已有 ', @employee_count, ' 条数据')
    END AS '检查结果';

-- 检查是否存在测试部门
SET @test_dept_id = (SELECT dept_id FROM hrm_dept WHERE dept_name = '技术部' AND del_flag = 0 LIMIT 1);

-- 如果没有技术部，创建一个
INSERT INTO hrm_dept (
    dept_id,
    dept_name,
    dept_no,
    dept_type,
    parent_id,
    create_time,
    del_flag
)
SELECT 
    REPLACE(UUID(), '-', ''),
    '技术部',
    'TECH',
    '1',
    '0',
    NOW(),
    0
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM hrm_dept WHERE dept_name = '技术部' AND del_flag = 0
);

-- 获取技术部ID
SET @test_dept_id = (SELECT dept_id FROM hrm_dept WHERE dept_name = '技术部' AND del_flag = 0 LIMIT 1);

-- 如果员工表无数据，添加测试员工
-- 员工1：张三
SET @emp1_id = REPLACE(UUID(), '-', '');
INSERT INTO hrm_employee (
    employee_id,
    staff_name,
    gender,
    dept_id,
    status,
    create_time,
    del_flag
)
SELECT 
    @emp1_id,
    '张三',
    '1',
    @test_dept_id,
    '1',
    NOW(),
    0
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM hrm_employee WHERE staff_name = '张三' AND del_flag = 0
);

-- 添加张三的就职信息
INSERT INTO hrm_employed_info (
    info_id,
    employee_id,
    org_id,
    job_no,
    position,
    hire_date,
    create_time,
    del_flag
)
SELECT 
    REPLACE(UUID(), '-', ''),
    @emp1_id,
    @test_dept_id,
    'EMP001',
    '高级工程师',
    '2024-01-01',
    NOW(),
    0
FROM DUAL
WHERE EXISTS (
    SELECT 1 FROM hrm_employee WHERE employee_id = @emp1_id
)
AND NOT EXISTS (
    SELECT 1 FROM hrm_employed_info WHERE employee_id = @emp1_id AND del_flag = 0
);

-- 员工2：李四
SET @emp2_id = REPLACE(UUID(), '-', '');
INSERT INTO hrm_employee (
    employee_id,
    staff_name,
    gender,
    dept_id,
    status,
    create_time,
    del_flag
)
SELECT 
    @emp2_id,
    '李四',
    '1',
    @test_dept_id,
    '1',
    NOW(),
    0
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM hrm_employee WHERE staff_name = '李四' AND del_flag = 0
);

-- 添加李四的就职信息
INSERT INTO hrm_employed_info (
    info_id,
    employee_id,
    org_id,
    job_no,
    position,
    hire_date,
    create_time,
    del_flag
)
SELECT 
    REPLACE(UUID(), '-', ''),
    @emp2_id,
    @test_dept_id,
    'EMP002',
    '工程师',
    '2024-02-01',
    NOW(),
    0
FROM DUAL
WHERE EXISTS (
    SELECT 1 FROM hrm_employee WHERE employee_id = @emp2_id
)
AND NOT EXISTS (
    SELECT 1 FROM hrm_employed_info WHERE employee_id = @emp2_id AND del_flag = 0
);

-- 员工3：王五
SET @emp3_id = REPLACE(UUID(), '-', '');
INSERT INTO hrm_employee (
    employee_id,
    staff_name,
    gender,
    dept_id,
    status,
    create_time,
    del_flag
)
SELECT 
    @emp3_id,
    '王五',
    '2',
    @test_dept_id,
    '1',
    NOW(),
    0
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM hrm_employee WHERE staff_name = '王五' AND del_flag = 0
);

-- 添加王五的就职信息
INSERT INTO hrm_employed_info (
    info_id,
    employee_id,
    org_id,
    job_no,
    position,
    hire_date,
    create_time,
    del_flag
)
SELECT 
    REPLACE(UUID(), '-', ''),
    @emp3_id,
    @test_dept_id,
    'EMP003',
    '测试工程师',
    '2024-03-01',
    NOW(),
    0
FROM DUAL
WHERE EXISTS (
    SELECT 1 FROM hrm_employee WHERE employee_id = @emp3_id
)
AND NOT EXISTS (
    SELECT 1 FROM hrm_employed_info WHERE employee_id = @emp3_id AND del_flag = 0
);

-- 显示添加的员工
SELECT 
    e.staff_name AS '员工姓名',
    ei.job_no AS '工号',
    d.dept_name AS '部门',
    ei.position AS '职位'
FROM hrm_employee e
LEFT JOIN hrm_employed_info ei ON e.employee_id = ei.employee_id AND ei.del_flag = 0
LEFT JOIN hrm_dept d ON e.dept_id = d.dept_id AND d.del_flag = 0
WHERE e.del_flag = 0
ORDER BY e.create_time DESC
LIMIT 10;

-- -------------------------------------------------------------------
-- 3. 验证数据
-- -------------------------------------------------------------------
SELECT '' AS '';
SELECT '========================================' AS '';
SELECT '数据初始化完成！' AS '状态';
SELECT '========================================' AS '';

SELECT '' AS '';
SELECT '数据统计：' AS '标题';
SELECT '----------------------------------------' AS '';

SELECT 
    '项目数据' AS '类型',
    COUNT(*) AS '数量',
    '条' AS '单位'
FROM prj_project 
WHERE del_flag = 0
UNION ALL
SELECT 
    '员工数据' AS '类型',
    COUNT(*) AS '数量',
    '个' AS '单位'
FROM hrm_employee 
WHERE del_flag = 0
UNION ALL
SELECT 
    '部门数据' AS '类型',
    COUNT(*) AS '数量',
    '个' AS '单位'
FROM hrm_dept 
WHERE del_flag = 0;

SELECT '' AS '';
SELECT '现在可以在项目人员管理中添加成员了！' AS '提示';
SELECT '1. 刷新前端页面（F5）' AS '';
SELECT '2. 项目下拉框应该显示：测试项目-ERP系统开发等' AS '';
SELECT '3. 员工下拉框应该显示：张三、李四、王五' AS '';
SELECT '' AS '';

