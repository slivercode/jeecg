-- ===================================================================
-- 部门管理模块 - 建表脚本
-- ===================================================================

-- -------------------------------------------------------------------
-- 1. hrm_dept - 人事部门表
-- -------------------------------------------------------------------
DROP TABLE IF EXISTS `hrm_dept`;
CREATE TABLE `hrm_dept` (
  `dept_id` VARCHAR(32) NOT NULL COMMENT '部门主键ID',
  `parent_id` VARCHAR(32) COMMENT '父部门ID',
  `dept_name` VARCHAR(100) NOT NULL COMMENT '部门名称',
  `dept_code` VARCHAR(64) COMMENT '部门编码',
  `dept_order` INT(11) DEFAULT 0 COMMENT '排序',
  `description` VARCHAR(500) COMMENT '描述',
  `org_id` VARCHAR(32) COMMENT '组织ID',
  `post_is_manager` VARCHAR(20) COMMENT '是否主管(0:否 1:是)',
  `post_type` VARCHAR(20) COMMENT '岗位类型',
  `post_name` VARCHAR(40) COMMENT '岗位名称',
  `enabled` VARCHAR(20) DEFAULT '1' COMMENT '有效(0:无效 1:有效)',
  `create_by` VARCHAR(32) COMMENT '创建人',
  `create_time` DATETIME COMMENT '创建时间',
  `update_by` VARCHAR(32) COMMENT '更新人',
  `update_time` DATETIME COMMENT '更新时间',
  `del_flag` TINYINT(1) DEFAULT 0 COMMENT '删除标志(0-正常,1-已删除)',
  PRIMARY KEY (`dept_id`),
  INDEX `idx_parent_id` (`parent_id`),
  INDEX `idx_dept_name` (`dept_name`),
  INDEX `idx_dept_code` (`dept_code`),
  INDEX `idx_del_flag` (`del_flag`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='人事部门表';

-- -------------------------------------------------------------------
-- 2. hrm_dept_employee - 人事部门员工表
-- -------------------------------------------------------------------
DROP TABLE IF EXISTS `hrm_dept_employee`;
CREATE TABLE `hrm_dept_employee` (
  `id` VARCHAR(32) NOT NULL COMMENT '主键ID',
  `dept_id` VARCHAR(32) NOT NULL COMMENT '部门ID',
  `employee_id` VARCHAR(32) NOT NULL COMMENT '员工主键ID',
  `org_id` VARCHAR(32) COMMENT '组织ID',
  `post_is_manager` VARCHAR(20) COMMENT '是否主管(0:否 1:是)',
  `post_type` VARCHAR(20) COMMENT '岗位类型(0:否 1:是)',
  `post_name` VARCHAR(40) COMMENT '岗位名称',
  `enabled` VARCHAR(20) DEFAULT '1' COMMENT '有效状态(0:无效 1:有效)',
  `emp_dept_id` INT COMMENT '部门员工标识ID',
  `create_user_id` VARCHAR(32) COMMENT '创建人ID',
  `create_time` DATETIME COMMENT '创建时间',
  `modify_user_id` VARCHAR(32) COMMENT '修改人ID',
  `modify_time` DATETIME COMMENT '修改时间',
  PRIMARY KEY (`id`),
  UNIQUE INDEX `uniq_employee_dept` (`employee_id`, `dept_id`),
  INDEX `idx_dept_id` (`dept_id`),
  INDEX `idx_employee_id` (`employee_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='人事部门员工表';

-- -------------------------------------------------------------------
-- 3. 菜单数据初始化
-- -------------------------------------------------------------------

-- 删除可能存在的旧菜单数据（按钮权限）
DELETE FROM `sys_permission` WHERE `id` IN ('4071', '4072', '4073', '4074', '4075');

-- 删除可能存在的旧菜单数据（二级菜单）
DELETE FROM `sys_permission` WHERE `id` = '4070';

-- 二级菜单：组织结构
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `url`, `component`, `is_route`, `component_name`, `redirect`, `menu_type`, `perms`, `perms_type`, `sort_no`, `always_show`, `icon`, `is_leaf`, `keep_alive`, `hidden`, `hide_tab`, `description`, `create_by`, `create_time`, `update_by`, `update_time`, `del_flag`, `rule_flag`, `status`, `internal_or_external`)
VALUES ('4070', '4060', '组织结构', '/hrm/dept', 'hrm/dept/HrmDeptList', 1, 'HrmDeptList', NULL, 1, 'hrm:dept:list', '1', 2, 0, 'ion:git-network-outline', 0, 1, 0, 0, NULL, 'admin', NOW(), NULL, NULL, 0, 0, '1', 0);

-- 按钮权限：查询
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `url`, `component`, `is_route`, `component_name`, `redirect`, `menu_type`, `perms`, `perms_type`, `sort_no`, `always_show`, `icon`, `is_leaf`, `keep_alive`, `hidden`, `hide_tab`, `description`, `create_by`, `create_time`, `update_by`, `update_time`, `del_flag`, `rule_flag`, `status`, `internal_or_external`)
VALUES ('4071', '4070', '查询', NULL, NULL, 0, NULL, NULL, 2, 'hrm:dept:query', '1', 1, 0, NULL, 1, 0, 0, 0, NULL, 'admin', NOW(), NULL, NULL, 0, 0, '1', 0);

-- 按钮权限：新增
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `url`, `component`, `is_route`, `component_name`, `redirect`, `menu_type`, `perms`, `perms_type`, `sort_no`, `always_show`, `icon`, `is_leaf`, `keep_alive`, `hidden`, `hide_tab`, `description`, `create_by`, `create_time`, `update_by`, `update_time`, `del_flag`, `rule_flag`, `status`, `internal_or_external`)
VALUES ('4072', '4070', '新增', NULL, NULL, 0, NULL, NULL, 2, 'hrm:dept:add', '1', 2, 0, NULL, 1, 0, 0, 0, NULL, 'admin', NOW(), NULL, NULL, 0, 0, '1', 0);

-- 按钮权限：编辑
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `url`, `component`, `is_route`, `component_name`, `redirect`, `menu_type`, `perms`, `perms_type`, `sort_no`, `always_show`, `icon`, `is_leaf`, `keep_alive`, `hidden`, `hide_tab`, `description`, `create_by`, `create_time`, `update_by`, `update_time`, `del_flag`, `rule_flag`, `status`, `internal_or_external`)
VALUES ('4073', '4070', '编辑', NULL, NULL, 0, NULL, NULL, 2, 'hrm:dept:edit', '1', 3, 0, NULL, 1, 0, 0, 0, NULL, 'admin', NOW(), NULL, NULL, 0, 0, '1', 0);

-- 按钮权限：删除
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `url`, `component`, `is_route`, `component_name`, `redirect`, `menu_type`, `perms`, `perms_type`, `sort_no`, `always_show`, `icon`, `is_leaf`, `keep_alive`, `hidden`, `hide_tab`, `description`, `create_by`, `create_time`, `update_by`, `update_time`, `del_flag`, `rule_flag`, `status`, `internal_or_external`)
VALUES ('4074', '4070', '删除', NULL, NULL, 0, NULL, NULL, 2, 'hrm:dept:delete', '1', 4, 0, NULL, 1, 0, 0, 0, NULL, 'admin', NOW(), NULL, NULL, 0, 0, '1', 0);

-- 按钮权限：员工分配
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `url`, `component`, `is_route`, `component_name`, `redirect`, `menu_type`, `perms`, `perms_type`, `sort_no`, `always_show`, `icon`, `is_leaf`, `keep_alive`, `hidden`, `hide_tab`, `description`, `create_by`, `create_time`, `update_by`, `update_time`, `del_flag`, `rule_flag`, `status`, `internal_or_external`)
VALUES ('4075', '4070', '员工分配', NULL, NULL, 0, NULL, NULL, 2, 'hrm:dept:assign', '1', 5, 0, NULL, 1, 0, 0, 0, NULL, 'admin', NOW(), NULL, NULL, 0, 0, '1', 0);

-- -------------------------------------------------------------------
-- 4. 数据字典初始化（可选）
-- -------------------------------------------------------------------

-- 删除可能存在的旧字典数据
DELETE FROM `sys_dict_item` WHERE `dict_id` IN ('hrm_post_type_dict', 'hrm_enabled_status_dict');
DELETE FROM `sys_dict` WHERE `id` IN ('hrm_post_type_dict', 'hrm_enabled_status_dict');

-- 岗位类型字典
INSERT INTO `sys_dict` (`id`, `dict_name`, `dict_code`, `description`, `del_flag`, `create_by`, `create_time`, `update_by`, `update_time`, `type`)
VALUES ('hrm_post_type_dict', '岗位类型', 'post_type', '岗位类型字典', 0, 'admin', NOW(), NULL, NULL, 0);

INSERT INTO `sys_dict_item` (`id`, `dict_id`, `item_text`, `item_value`, `description`, `sort_order`, `status`, `create_by`, `create_time`, `update_by`, `update_time`)
VALUES ('hrm_post_type_0', 'hrm_post_type_dict', '否', '0', NULL, 1, 1, 'admin', NOW(), NULL, NULL);

INSERT INTO `sys_dict_item` (`id`, `dict_id`, `item_text`, `item_value`, `description`, `sort_order`, `status`, `create_by`, `create_time`, `update_by`, `update_time`)
VALUES ('hrm_post_type_1', 'hrm_post_type_dict', '是', '1', NULL, 2, 1, 'admin', NOW(), NULL, NULL);

-- 有效状态字典
INSERT INTO `sys_dict` (`id`, `dict_name`, `dict_code`, `description`, `del_flag`, `create_by`, `create_time`, `update_by`, `update_time`, `type`)
VALUES ('hrm_enabled_status_dict', '有效状态', 'enabled_status', '有效状态字典', 0, 'admin', NOW(), NULL, NULL, 0);

INSERT INTO `sys_dict_item` (`id`, `dict_id`, `item_text`, `item_value`, `description`, `sort_order`, `status`, `create_by`, `create_time`, `update_by`, `update_time`)
VALUES ('hrm_enabled_0', 'hrm_enabled_status_dict', '无效', '0', NULL, 1, 1, 'admin', NOW(), NULL, NULL);

INSERT INTO `sys_dict_item` (`id`, `dict_id`, `item_text`, `item_value`, `description`, `sort_order`, `status`, `create_by`, `create_time`, `update_by`, `update_time`)
VALUES ('hrm_enabled_1', 'hrm_enabled_status_dict', '有效', '1', NULL, 2, 1, 'admin', NOW(), NULL, NULL);


