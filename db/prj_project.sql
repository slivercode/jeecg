-- ===================================================================
-- 项目管理模块 - 建表脚本
-- ===================================================================
-- 说明: 本脚本包含项目管理相关的表结构、视图、菜单权限等初始化内容
-- 版本: v1.0.0
-- 日期: 2025-10-29
-- ===================================================================

-- -------------------------------------------------------------------
-- 1. prj_project - 项目基本信息表 (新增)
-- -------------------------------------------------------------------
DROP TABLE IF EXISTS `prj_project`;
CREATE TABLE `prj_project` (
  `project_id` VARCHAR(32) NOT NULL COMMENT '主键ID',
  `project_no` VARCHAR(50) DEFAULT NULL COMMENT '项目编号',
  `project_name` VARCHAR(200) NOT NULL COMMENT '项目名称',
  `description` VARCHAR(500) DEFAULT NULL COMMENT '项目描述',
  `start_date` DATE DEFAULT NULL COMMENT '开始日期',
  `end_date` DATE DEFAULT NULL COMMENT '结束日期',
  `project_status` VARCHAR(10) DEFAULT '20' COMMENT '项目状态(10:待立项,20:进行中,30:已暂停,40:已结项,50:已取消)',
  `project_manager` VARCHAR(32) DEFAULT NULL COMMENT '项目经理ID(关联hrm_employee)',
  `project_type` VARCHAR(20) DEFAULT NULL COMMENT '项目类型(DEV:研发项目,PROD:生产项目,SALE:销售项目,OTHER:其他)',
  `create_by` VARCHAR(50) DEFAULT NULL COMMENT '创建人',
  `create_time` DATETIME DEFAULT NULL COMMENT '创建时间',
  `update_by` VARCHAR(50) DEFAULT NULL COMMENT '更新人',
  `update_time` DATETIME DEFAULT NULL COMMENT '更新时间',
  `del_flag` TINYINT(1) DEFAULT 0 COMMENT '删除标志(0-正常,1-已删除)',
  PRIMARY KEY (`project_id`),
  UNIQUE KEY `uk_project_no` (`project_no`),
  KEY `idx_project_name` (`project_name`),
  KEY `idx_project_status` (`project_status`),
  KEY `idx_project_manager` (`project_manager`),
  KEY `idx_project_type` (`project_type`),
  KEY `idx_del_flag` (`del_flag`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='项目基本信息表';

-- -------------------------------------------------------------------
-- 2. prj_project_member - 项目人员关系表 (新增)
-- -------------------------------------------------------------------
DROP TABLE IF EXISTS `prj_project_member`;
CREATE TABLE `prj_project_member` (
  `member_id` VARCHAR(32) NOT NULL COMMENT '主键ID',
  `org_id` VARCHAR(32) NOT NULL COMMENT '组织ID',
  `project_id` VARCHAR(32) NOT NULL COMMENT '项目ID(关联prj_project)',
  `employee_id` VARCHAR(32) NOT NULL COMMENT '员工ID(关联hrm_employee)',
  `role_type` VARCHAR(20) DEFAULT NULL COMMENT '项目角色(PM:项目经理,DEV:开发人员,TEST:测试人员,OTHER:其他)',
  `join_date` DATE DEFAULT NULL COMMENT '加入日期',
  `leave_date` DATE DEFAULT NULL COMMENT '离开日期',
  `work_ratio` DECIMAL(5,2) DEFAULT NULL COMMENT '工作占比(%)',
  `member_status` VARCHAR(10) DEFAULT '1' COMMENT '成员状态(0:已退出,1:在项目中)',
  `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
  `create_user_id` VARCHAR(32) DEFAULT NULL COMMENT '创建人',
  `create_time` DATETIME DEFAULT NULL COMMENT '创建时间',
  `modify_user_id` VARCHAR(32) DEFAULT NULL COMMENT '修改人',
  `modify_time` DATETIME DEFAULT NULL COMMENT '修改时间',
  `del_flag` TINYINT(1) DEFAULT 0 COMMENT '删除标志(0-正常,1-已删除)',
  PRIMARY KEY (`member_id`),
  KEY `idx_project` (`project_id`),
  KEY `idx_employee` (`employee_id`),
  KEY `idx_org` (`org_id`),
  KEY `idx_member_status` (`member_status`),
  KEY `idx_del_flag` (`del_flag`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='项目人员关系表';

-- -------------------------------------------------------------------
-- 3. v_project_member_info - 项目人员信息视图
-- -------------------------------------------------------------------
DROP VIEW IF EXISTS `v_project_member_info`;
CREATE VIEW `v_project_member_info` AS
SELECT 
    pm.member_id,
    pm.org_id,
    pm.project_id,
    p.project_no,
    p.project_name,
    p.project_status,
    p.project_type,
    pm.employee_id,
    e.staff_name,
    ei.job_no,
    ei.org_id AS employee_org_id,
    d.dept_name,
    pm.role_type,
    pm.join_date,
    pm.leave_date,
    pm.work_ratio,
    pm.member_status,
    pm.remark,
    pm.create_time,
    pm.modify_time
FROM prj_project_member pm
LEFT JOIN prj_project p ON pm.project_id = p.project_id AND p.del_flag = 0
LEFT JOIN hrm_employee e ON pm.employee_id = e.employee_id AND e.del_flag = 0
LEFT JOIN hrm_employed_info ei ON e.employee_id = ei.employee_id AND ei.del_flag = 0
LEFT JOIN hrm_dept d ON ei.org_id = d.dept_id AND d.del_flag = 0
WHERE pm.del_flag = 0;

-- -------------------------------------------------------------------
-- 4. 数据字典初始化
-- -------------------------------------------------------------------

-- 删除可能存在的旧字典数据
DELETE FROM `sys_dict` WHERE `dict_code` IN ('project_status', 'project_type', 'project_role_type');
DELETE FROM `sys_dict_item` WHERE `dict_id` IN (
    SELECT id FROM `sys_dict` WHERE `dict_code` IN ('project_status', 'project_type', 'project_role_type')
);

-- 项目状态字典
INSERT INTO `sys_dict` (`id`, `dict_name`, `dict_code`, `description`, `del_flag`, `create_by`, `create_time`, `type`)
VALUES (REPLACE(UUID(), '-', ''), '项目状态', 'project_status', '项目状态字典', 0, 'admin', NOW(), 0);

SET @dict_id = (SELECT id FROM `sys_dict` WHERE dict_code = 'project_status');
INSERT INTO `sys_dict_item` (`id`, `dict_id`, `item_text`, `item_value`, `description`, `sort_order`, `status`, `create_by`, `create_time`)
VALUES 
(REPLACE(UUID(), '-', ''), @dict_id, '待立项', '10', '项目待立项状态', 1, 1, 'admin', NOW()),
(REPLACE(UUID(), '-', ''), @dict_id, '进行中', '20', '项目进行中状态', 2, 1, 'admin', NOW()),
(REPLACE(UUID(), '-', ''), @dict_id, '已暂停', '30', '项目已暂停状态', 3, 1, 'admin', NOW()),
(REPLACE(UUID(), '-', ''), @dict_id, '已结项', '40', '项目已结项状态', 4, 1, 'admin', NOW()),
(REPLACE(UUID(), '-', ''), @dict_id, '已取消', '50', '项目已取消状态', 5, 1, 'admin', NOW());

-- 项目类型字典
INSERT INTO `sys_dict` (`id`, `dict_name`, `dict_code`, `description`, `del_flag`, `create_by`, `create_time`, `type`)
VALUES (REPLACE(UUID(), '-', ''), '项目类型', 'project_type', '项目类型字典', 0, 'admin', NOW(), 0);

SET @dict_id = (SELECT id FROM `sys_dict` WHERE dict_code = 'project_type');
INSERT INTO `sys_dict_item` (`id`, `dict_id`, `item_text`, `item_value`, `description`, `sort_order`, `status`, `create_by`, `create_time`)
VALUES 
(REPLACE(UUID(), '-', ''), @dict_id, '研发项目', 'DEV', '研发项目', 1, 1, 'admin', NOW()),
(REPLACE(UUID(), '-', ''), @dict_id, '生产项目', 'PROD', '生产项目', 2, 1, 'admin', NOW()),
(REPLACE(UUID(), '-', ''), @dict_id, '销售项目', 'SALE', '销售项目', 3, 1, 'admin', NOW()),
(REPLACE(UUID(), '-', ''), @dict_id, '其他', 'OTHER', '其他类型项目', 4, 1, 'admin', NOW());

-- 项目角色字典
INSERT INTO `sys_dict` (`id`, `dict_name`, `dict_code`, `description`, `del_flag`, `create_by`, `create_time`, `type`)
VALUES (REPLACE(UUID(), '-', ''), '项目角色', 'project_role_type', '项目角色字典', 0, 'admin', NOW(), 0);

SET @dict_id = (SELECT id FROM `sys_dict` WHERE dict_code = 'project_role_type');
INSERT INTO `sys_dict_item` (`id`, `dict_id`, `item_text`, `item_value`, `description`, `sort_order`, `status`, `create_by`, `create_time`)
VALUES 
(REPLACE(UUID(), '-', ''), @dict_id, '项目经理', 'PM', '项目经理', 1, 1, 'admin', NOW()),
(REPLACE(UUID(), '-', ''), @dict_id, '开发人员', 'DEV', '开发人员', 2, 1, 'admin', NOW()),
(REPLACE(UUID(), '-', ''), @dict_id, '测试人员', 'TEST', '测试人员', 3, 1, 'admin', NOW()),
(REPLACE(UUID(), '-', ''), @dict_id, '需求分析', 'BA', '需求分析师', 4, 1, 'admin', NOW()),
(REPLACE(UUID(), '-', ''), @dict_id, '架构设计', 'ARCH', '架构师', 5, 1, 'admin', NOW()),
(REPLACE(UUID(), '-', ''), @dict_id, '其他', 'OTHER', '其他角色', 6, 1, 'admin', NOW());

-- -------------------------------------------------------------------
-- 5. 菜单权限初始化
-- -------------------------------------------------------------------

-- 删除可能存在的旧菜单数据（按钮权限）
DELETE FROM `sys_permission` WHERE `id` IN ('5012', '5013', '5014', '5015', '5016', '5017', '5018', '5019', '5020', '5021', '5022', '5023', '5024', '5025', '5026', '5027');

-- 删除可能存在的旧菜单数据（二级菜单）
DELETE FROM `sys_permission` WHERE `id` IN ('5010', '5011');

-- 删除可能存在的旧菜单数据（一级菜单）
DELETE FROM `sys_permission` WHERE `id` = '5009';

-- 一级菜单：项目管理
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `url`, `component`, `is_route`, `component_name`, `redirect`, `menu_type`, `perms`, `perms_type`, `sort_no`, `always_show`, `icon`, `is_leaf`, `keep_alive`, `hidden`, `hide_tab`, `description`, `create_by`, `create_time`, `update_by`, `update_time`, `del_flag`, `rule_flag`, `status`, `internal_or_external`)
VALUES ('5009', NULL, '项目管理', '/project', 'LAYOUT', 1, NULL, '/project/list', 0, NULL, '1', 150, 0, 'ion:briefcase-outline', 0, 0, 0, 0, NULL, 'admin', NOW(), NULL, NULL, 0, 0, '1', 0);

-- 二级菜单：项目列表
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `url`, `component`, `is_route`, `component_name`, `redirect`, `menu_type`, `perms`, `perms_type`, `sort_no`, `always_show`, `icon`, `is_leaf`, `keep_alive`, `hidden`, `hide_tab`, `description`, `create_by`, `create_time`, `update_by`, `update_time`, `del_flag`, `rule_flag`, `status`, `internal_or_external`)
VALUES ('5010', '5009', '项目列表', '/project/list', 'project/MstProjectList', 1, 'MstProjectList', NULL, 1, 'project:list', '1', 1, 0, 'ion:list-outline', 0, 1, 0, 0, NULL, 'admin', NOW(), NULL, NULL, 0, 0, '1', 0);

-- 项目列表 - 按钮权限：查询
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `url`, `component`, `is_route`, `component_name`, `redirect`, `menu_type`, `perms`, `perms_type`, `sort_no`, `always_show`, `icon`, `is_leaf`, `keep_alive`, `hidden`, `hide_tab`, `description`, `create_by`, `create_time`, `update_by`, `update_time`, `del_flag`, `rule_flag`, `status`, `internal_or_external`)
VALUES ('5012', '5010', '查询', NULL, NULL, 0, NULL, NULL, 2, 'project:query', '1', 1, 0, NULL, 1, 0, 0, 0, NULL, 'admin', NOW(), NULL, NULL, 0, 0, '1', 0);

-- 项目列表 - 按钮权限：新增
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `url`, `component`, `is_route`, `component_name`, `redirect`, `menu_type`, `perms`, `perms_type`, `sort_no`, `always_show`, `icon`, `is_leaf`, `keep_alive`, `hidden`, `hide_tab`, `description`, `create_by`, `create_time`, `update_by`, `update_time`, `del_flag`, `rule_flag`, `status`, `internal_or_external`)
VALUES ('5013', '5010', '新增', NULL, NULL, 0, NULL, NULL, 2, 'project:add', '1', 2, 0, NULL, 1, 0, 0, 0, NULL, 'admin', NOW(), NULL, NULL, 0, 0, '1', 0);

-- 项目列表 - 按钮权限：编辑
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `url`, `component`, `is_route`, `component_name`, `redirect`, `menu_type`, `perms`, `perms_type`, `sort_no`, `always_show`, `icon`, `is_leaf`, `keep_alive`, `hidden`, `hide_tab`, `description`, `create_by`, `create_time`, `update_by`, `update_time`, `del_flag`, `rule_flag`, `status`, `internal_or_external`)
VALUES ('5014', '5010', '编辑', NULL, NULL, 0, NULL, NULL, 2, 'project:edit', '1', 3, 0, NULL, 1, 0, 0, 0, NULL, 'admin', NOW(), NULL, NULL, 0, 0, '1', 0);

-- 项目列表 - 按钮权限：删除
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `url`, `component`, `is_route`, `component_name`, `redirect`, `menu_type`, `perms`, `perms_type`, `sort_no`, `always_show`, `icon`, `is_leaf`, `keep_alive`, `hidden`, `hide_tab`, `description`, `create_by`, `create_time`, `update_by`, `update_time`, `del_flag`, `rule_flag`, `status`, `internal_or_external`)
VALUES ('5015', '5010', '删除', NULL, NULL, 0, NULL, NULL, 2, 'project:delete', '1', 4, 0, NULL, 1, 0, 0, 0, NULL, 'admin', NOW(), NULL, NULL, 0, 0, '1', 0);

-- 项目列表 - 按钮权限：导出
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `url`, `component`, `is_route`, `component_name`, `redirect`, `menu_type`, `perms`, `perms_type`, `sort_no`, `always_show`, `icon`, `is_leaf`, `keep_alive`, `hidden`, `hide_tab`, `description`, `create_by`, `create_time`, `update_by`, `update_time`, `del_flag`, `rule_flag`, `status`, `internal_or_external`)
VALUES ('5016', '5010', '导出', NULL, NULL, 0, NULL, NULL, 2, 'project:export', '1', 5, 0, NULL, 1, 0, 0, 0, NULL, 'admin', NOW(), NULL, NULL, 0, 0, '1', 0);

-- 项目列表 - 按钮权限：变更状态
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `url`, `component`, `is_route`, `component_name`, `redirect`, `menu_type`, `perms`, `perms_type`, `sort_no`, `always_show`, `icon`, `is_leaf`, `keep_alive`, `hidden`, `hide_tab`, `description`, `create_by`, `create_time`, `update_by`, `update_time`, `del_flag`, `rule_flag`, `status`, `internal_or_external`)
VALUES ('5017', '5010', '变更状态', NULL, NULL, 0, NULL, NULL, 2, 'project:changeStatus', '1', 6, 0, NULL, 1, 0, 0, 0, NULL, 'admin', NOW(), NULL, NULL, 0, 0, '1', 0);

-- 二级菜单：项目人员管理
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `url`, `component`, `is_route`, `component_name`, `redirect`, `menu_type`, `perms`, `perms_type`, `sort_no`, `always_show`, `icon`, `is_leaf`, `keep_alive`, `hidden`, `hide_tab`, `description`, `create_by`, `create_time`, `update_by`, `update_time`, `del_flag`, `rule_flag`, `status`, `internal_or_external`)
VALUES ('5011', '5009', '项目人员管理', '/project/member', 'project/ProjectMemberList', 1, 'ProjectMemberList', NULL, 1, 'project:member:list', '1', 2, 0, 'ion:people-outline', 0, 1, 0, 0, NULL, 'admin', NOW(), NULL, NULL, 0, 0, '1', 0);

-- 项目人员管理 - 按钮权限：查询
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `url`, `component`, `is_route`, `component_name`, `redirect`, `menu_type`, `perms`, `perms_type`, `sort_no`, `always_show`, `icon`, `is_leaf`, `keep_alive`, `hidden`, `hide_tab`, `description`, `create_by`, `create_time`, `update_by`, `update_time`, `del_flag`, `rule_flag`, `status`, `internal_or_external`)
VALUES ('5018', '5011', '查询', NULL, NULL, 0, NULL, NULL, 2, 'project:member:query', '1', 1, 0, NULL, 1, 0, 0, 0, NULL, 'admin', NOW(), NULL, NULL, 0, 0, '1', 0);

-- 项目人员管理 - 按钮权限：新增
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `url`, `component`, `is_route`, `component_name`, `redirect`, `menu_type`, `perms`, `perms_type`, `sort_no`, `always_show`, `icon`, `is_leaf`, `keep_alive`, `hidden`, `hide_tab`, `description`, `create_by`, `create_time`, `update_by`, `update_time`, `del_flag`, `rule_flag`, `status`, `internal_or_external`)
VALUES ('5019', '5011', '新增', NULL, NULL, 0, NULL, NULL, 2, 'project:member:add', '1', 2, 0, NULL, 1, 0, 0, 0, NULL, 'admin', NOW(), NULL, NULL, 0, 0, '1', 0);

-- 项目人员管理 - 按钮权限：编辑
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `url`, `component`, `is_route`, `component_name`, `redirect`, `menu_type`, `perms`, `perms_type`, `sort_no`, `always_show`, `icon`, `is_leaf`, `keep_alive`, `hidden`, `hide_tab`, `description`, `create_by`, `create_time`, `update_by`, `update_time`, `del_flag`, `rule_flag`, `status`, `internal_or_external`)
VALUES ('5020', '5011', '编辑', NULL, NULL, 0, NULL, NULL, 2, 'project:member:edit', '1', 3, 0, NULL, 1, 0, 0, 0, NULL, 'admin', NOW(), NULL, NULL, 0, 0, '1', 0);

-- 项目人员管理 - 按钮权限：删除
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `url`, `component`, `is_route`, `component_name`, `redirect`, `menu_type`, `perms`, `perms_type`, `sort_no`, `always_show`, `icon`, `is_leaf`, `keep_alive`, `hidden`, `hide_tab`, `description`, `create_by`, `create_time`, `update_by`, `update_time`, `del_flag`, `rule_flag`, `status`, `internal_or_external`)
VALUES ('5021', '5011', '删除', NULL, NULL, 0, NULL, NULL, 2, 'project:member:delete', '1', 4, 0, NULL, 1, 0, 0, 0, NULL, 'admin', NOW(), NULL, NULL, 0, 0, '1', 0);

-- 项目人员管理 - 按钮权限：批量新增
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `url`, `component`, `is_route`, `component_name`, `redirect`, `menu_type`, `perms`, `perms_type`, `sort_no`, `always_show`, `icon`, `is_leaf`, `keep_alive`, `hidden`, `hide_tab`, `description`, `create_by`, `create_time`, `update_by`, `update_time`, `del_flag`, `rule_flag`, `status`, `internal_or_external`)
VALUES ('5022', '5011', '批量新增', NULL, NULL, 0, NULL, NULL, 2, 'project:member:batchAdd', '1', 5, 0, NULL, 1, 0, 0, 0, NULL, 'admin', NOW(), NULL, NULL, 0, 0, '1', 0);

-- 项目人员管理 - 按钮权限：成员退出
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `url`, `component`, `is_route`, `component_name`, `redirect`, `menu_type`, `perms`, `perms_type`, `sort_no`, `always_show`, `icon`, `is_leaf`, `keep_alive`, `hidden`, `hide_tab`, `description`, `create_by`, `create_time`, `update_by`, `update_time`, `del_flag`, `rule_flag`, `status`, `internal_or_external`)
VALUES ('5023', '5011', '成员退出', NULL, NULL, 0, NULL, NULL, 2, 'project:member:leave', '1', 6, 0, NULL, 1, 0, 0, 0, NULL, 'admin', NOW(), NULL, NULL, 0, 0, '1', 0);

-- 项目人员管理 - 按钮权限：导出
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `url`, `component`, `is_route`, `component_name`, `redirect`, `menu_type`, `perms`, `perms_type`, `sort_no`, `always_show`, `icon`, `is_leaf`, `keep_alive`, `hidden`, `hide_tab`, `description`, `create_by`, `create_time`, `update_by`, `update_time`, `del_flag`, `rule_flag`, `status`, `internal_or_external`)
VALUES ('5024', '5011', '导出', NULL, NULL, 0, NULL, NULL, 2, 'project:member:export', '1', 7, 0, NULL, 1, 0, 0, 0, NULL, 'admin', NOW(), NULL, NULL, 0, 0, '1', 0);

-- 项目人员管理 - 按钮权限：导入
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `url`, `component`, `is_route`, `component_name`, `redirect`, `menu_type`, `perms`, `perms_type`, `sort_no`, `always_show`, `icon`, `is_leaf`, `keep_alive`, `hidden`, `hide_tab`, `description`, `create_by`, `create_time`, `update_by`, `update_time`, `del_flag`, `rule_flag`, `status`, `internal_or_external`)
VALUES ('5025', '5011', '导入', NULL, NULL, 0, NULL, NULL, 2, 'project:member:import', '1', 8, 0, NULL, 1, 0, 0, 0, NULL, 'admin', NOW(), NULL, NULL, 0, 0, '1', 0);

-- -------------------------------------------------------------------
-- 6. 完成提示
-- -------------------------------------------------------------------
SELECT '项目管理模块数据库初始化完成！' AS '执行结果';
SELECT '包含内容：' AS '说明';
SELECT '1. prj_project 表 (项目基本信息表)' AS '项目';
SELECT '2. prj_project_member 表 (项目人员关系表)' AS '项目';
SELECT '3. v_project_member_info 视图 (项目人员信息视图)' AS '项目';
SELECT '4. 数据字典 (项目状态、项目类型、项目角色)' AS '项目';
SELECT '5. 菜单权限 (项目管理一级菜单及子菜单)' AS '项目';


