-- ===============================================
-- 项目成员添加失败 - 诊断脚本
-- ===============================================
-- 功能：诊断项目成员添加时的数据库约束问题
-- 日期：2025-10-30
-- ===============================================

USE jeecgboot;

-- ============================================
-- 1. 检查员工表结构（是否有org_id字段）
-- ============================================
SELECT 
  '=== 员工表字段结构 ===' AS '检查项';

SELECT 
  COLUMN_NAME AS '字段名',
  DATA_TYPE AS '数据类型',
  CHARACTER_MAXIMUM_LENGTH AS '最大长度',
  IS_NULLABLE AS '可为空',
  COLUMN_COMMENT AS '注释'
FROM INFORMATION_SCHEMA.COLUMNS
WHERE TABLE_SCHEMA = 'jeecgboot'
  AND TABLE_NAME = 'hrm_employee'
  AND COLUMN_NAME IN ('employee_id', 'staff_name', 'org_id');

-- ============================================
-- 2. 检查员工数据（含org_id）
-- ============================================
SELECT 
  '=== 员工数据（含org_id） ===' AS '检查项';

SELECT 
  e.employee_id AS '员工ID',
  e.staff_name AS '员工姓名',
  e.org_id AS '直接org_id',
  ei.org_id AS '关联表org_id',
  d.dept_name AS '部门名称',
  IFNULL(e.org_id, ei.org_id) AS '有效org_id'
FROM hrm_employee e
LEFT JOIN hrm_employed_info ei ON e.employee_id = ei.employee_id
LEFT JOIN hrm_dept d ON IFNULL(e.org_id, ei.org_id) = d.dept_id
WHERE e.del_flag = 0
LIMIT 10;

-- ============================================
-- 3. 检查项目成员表的约束
-- ============================================
SELECT 
  '=== 项目成员表约束 ===' AS '检查项';

SELECT 
  CONSTRAINT_NAME AS '约束名',
  CONSTRAINT_TYPE AS '约束类型',
  TABLE_NAME AS '表名'
FROM INFORMATION_SCHEMA.TABLE_CONSTRAINTS
WHERE TABLE_SCHEMA = 'jeecgboot'
  AND TABLE_NAME = 'prj_project_member';

-- ============================================
-- 4. 检查项目成员表字段
-- ============================================
SELECT 
  '=== 项目成员表字段（重点：org_id） ===' AS '检查项';

SELECT 
  COLUMN_NAME AS '字段名',
  DATA_TYPE AS '数据类型',
  CHARACTER_MAXIMUM_LENGTH AS '最大长度',
  IS_NULLABLE AS '可为空',
  COLUMN_DEFAULT AS '默认值',
  COLUMN_COMMENT AS '注释'
FROM INFORMATION_SCHEMA.COLUMNS
WHERE TABLE_SCHEMA = 'jeecgboot'
  AND TABLE_NAME = 'prj_project_member'
  AND COLUMN_NAME IN ('member_id', 'org_id', 'project_id', 'employee_id');

-- ============================================
-- 5. 检查是否有重复数据（唯一约束冲突）
-- ============================================
SELECT 
  '=== 检查重复数据 ===' AS '检查项';

SELECT 
  project_id AS '项目ID',
  employee_id AS '员工ID',
  COUNT(*) AS '重复次数'
FROM prj_project_member
WHERE del_flag = 0
GROUP BY project_id, employee_id
HAVING COUNT(*) > 1;

-- 如果上面没有结果，说明没有重复数据
SELECT 
  CASE 
    WHEN COUNT(*) = 0 THEN '✅ 没有重复数据'
    ELSE CONCAT('❌ 发现', COUNT(*), '组重复数据')
  END AS '结果'
FROM (
  SELECT project_id, employee_id, COUNT(*) as cnt
  FROM prj_project_member
  WHERE del_flag = 0
  GROUP BY project_id, employee_id
  HAVING COUNT(*) > 1
) AS duplicates;

-- ============================================
-- 6. 获取有效的默认org_id（如果需要）
-- ============================================
SELECT 
  '=== 可用的组织ID ===' AS '检查项';

SELECT 
  dept_id AS '组织ID',
  dept_name AS '组织名称',
  org_code AS '组织编码'
FROM hrm_dept 
WHERE del_flag = 0 
ORDER BY dept_id
LIMIT 5;

-- ============================================
-- 7. 检查现有项目成员数据
-- ============================================
SELECT 
  '=== 现有项目成员数据（最近10条） ===' AS '检查项';

SELECT 
  pm.member_id AS '成员ID',
  p.project_name AS '项目名称',
  e.staff_name AS '员工姓名',
  pm.org_id AS 'org_id',
  pm.role_type AS '角色',
  pm.member_status AS '状态',
  pm.create_time AS '创建时间'
FROM prj_project_member pm
LEFT JOIN prj_project p ON pm.project_id = p.project_id
LEFT JOIN hrm_employee e ON pm.employee_id = e.employee_id
WHERE pm.del_flag = 0
ORDER BY pm.create_time DESC
LIMIT 10;

-- ============================================
-- 8. 诊断建议
-- ============================================
SELECT 
  '=== 诊断建议 ===' AS '检查项';

SELECT 
  CASE 
    WHEN EXISTS (
      SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS
      WHERE TABLE_SCHEMA = 'jeecgboot'
        AND TABLE_NAME = 'hrm_employee'
        AND COLUMN_NAME = 'org_id'
    ) THEN '✅ hrm_employee表有org_id字段'
    ELSE '❌ hrm_employee表没有org_id字段，需要从hrm_employed_info获取'
  END AS '员工org_id字段检查';

SELECT 
  CASE 
    WHEN EXISTS (
      SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS
      WHERE TABLE_SCHEMA = 'jeecgboot'
        AND TABLE_NAME = 'prj_project_member'
        AND COLUMN_NAME = 'org_id'
        AND IS_NULLABLE = 'NO'
    ) THEN '⚠️ prj_project_member.org_id是必填字段，前端必须提供'
    ELSE '✅ prj_project_member.org_id可为空'
  END AS '项目成员org_id约束检查';

-- ============================================
-- 完成
-- ============================================
SELECT 
  '=== 诊断完成 ===' AS '状态',
  NOW() AS '完成时间';

