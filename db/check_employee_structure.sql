-- 检查员工表结构
USE jeecgboot;

SELECT '========================================' AS '';
SELECT '检查员工相关表结构' AS '检查项';
SELECT '========================================' AS '';

-- 检查hrm_employee表结构
SELECT '' AS '';
SELECT 'hrm_employee 表字段：' AS '';
SHOW COLUMNS FROM hrm_employee;

-- 检查hrm_employed_info表结构（就职信息表）
SELECT '' AS '';
SELECT 'hrm_employed_info 表字段：' AS '';
SHOW COLUMNS FROM hrm_employed_info;

-- 检查hrm_dept表结构
SELECT '' AS '';
SELECT 'hrm_dept 表字段：' AS '';
SHOW COLUMNS FROM hrm_dept;

-- 查询员工数据（使用正确的关联）
SELECT '' AS '';
SELECT '员工数据示例：' AS '';
SELECT 
    e.employee_id,
    e.staff_name,
    ei.job_no,
    ei.org_id,
    d.dept_name
FROM hrm_employee e
LEFT JOIN hrm_employed_info ei ON e.employee_id = ei.employee_id AND ei.del_flag = 0
LEFT JOIN hrm_dept d ON ei.org_id = d.dept_id AND d.del_flag = 0
WHERE e.del_flag = 0
LIMIT 5;

