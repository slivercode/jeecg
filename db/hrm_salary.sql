-- ===================================================================
-- 工资管理系统 - 建表脚本
-- ===================================================================

-- -------------------------------------------------------------------
-- 1. hrm_salary_template - 工资模版表
-- -------------------------------------------------------------------
DROP TABLE IF EXISTS `hrm_salary_template`;
CREATE TABLE `hrm_salary_template` (
  `template_id` VARCHAR(32) NOT NULL COMMENT '模版字段主键ID',
  `template_name` VARCHAR(100) NOT NULL COMMENT '模版名称',
  `field_name` VARCHAR(100) NOT NULL COMMENT '字段名称',
  `field_code` VARCHAR(50) NOT NULL COMMENT '字段编码',
  `field_type` VARCHAR(2) NOT NULL COMMENT '字段类型(1-基本项,2-加项,3-减项)',
  `display_order` INT DEFAULT 0 COMMENT '显示顺序',
  `is_required` VARCHAR(2) DEFAULT '0' COMMENT '是否必填(0-否,1-是)',
  `calculation_formula` VARCHAR(500) COMMENT '计算公式',
  `status` VARCHAR(2) DEFAULT '1' COMMENT '状态(0-禁用,1-启用)',
  `create_by` VARCHAR(32) COMMENT '创建人',
  `create_time` DATETIME COMMENT '创建时间',
  `update_by` VARCHAR(32) COMMENT '更新人',
  `update_time` DATETIME COMMENT '更新时间',
  `del_flag` TINYINT(1) DEFAULT 0 COMMENT '删除标志(0-正常,1-已删除)',
  PRIMARY KEY (`template_id`),
  INDEX `idx_field_code` (`field_code`),
  INDEX `idx_field_type` (`field_type`),
  INDEX `idx_status` (`status`),
  INDEX `idx_del_flag` (`del_flag`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='工资模版表';

-- -------------------------------------------------------------------
-- 2. hrm_salary_base - 工资基数表
-- -------------------------------------------------------------------
DROP TABLE IF EXISTS `hrm_salary_base`;
CREATE TABLE `hrm_salary_base` (
  `base_id` VARCHAR(32) NOT NULL COMMENT '基数主键ID',
  `employee_id` VARCHAR(32) NOT NULL COMMENT '员工ID(关联hrm_employee)',
  `template_id` VARCHAR(32) NOT NULL COMMENT '模版字段ID(关联hrm_salary_template)',
  `base_amount` DECIMAL(10,2) DEFAULT 0.00 COMMENT '基数金额',
  `effective_date` DATE COMMENT '生效日期',
  `create_by` VARCHAR(32) COMMENT '创建人',
  `create_time` DATETIME COMMENT '创建时间',
  `update_by` VARCHAR(32) COMMENT '更新人',
  `update_time` DATETIME COMMENT '更新时间',
  `del_flag` TINYINT(1) DEFAULT 0 COMMENT '删除标志(0-正常,1-已删除)',
  PRIMARY KEY (`base_id`),
  UNIQUE INDEX `uniq_employee_template` (`employee_id`, `template_id`),
  INDEX `idx_employee_id` (`employee_id`),
  INDEX `idx_template_id` (`template_id`),
  INDEX `idx_del_flag` (`del_flag`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='工资基数表';

-- -------------------------------------------------------------------
-- 3. hrm_salary_entry - 工资录入表
-- -------------------------------------------------------------------
DROP TABLE IF EXISTS `hrm_salary_entry`;
CREATE TABLE `hrm_salary_entry` (
  `entry_id` VARCHAR(32) NOT NULL COMMENT '录入主键ID',
  `employee_id` VARCHAR(32) NOT NULL COMMENT '员工ID(关联hrm_employee)',
  `salary_month` VARCHAR(7) NOT NULL COMMENT '工资月份(YYYY-MM)',
  `template_id` VARCHAR(32) NOT NULL COMMENT '模版字段ID(关联hrm_salary_template)',
  `field_value` DECIMAL(10,2) DEFAULT 0.00 COMMENT '字段值',
  `entry_status` VARCHAR(2) DEFAULT '0' COMMENT '录入状态(0-未录入,1-部分录入,2-已完成)',
  `remark` VARCHAR(500) COMMENT '备注',
  `create_by` VARCHAR(32) COMMENT '创建人',
  `create_time` DATETIME COMMENT '创建时间',
  `update_by` VARCHAR(32) COMMENT '更新人',
  `update_time` DATETIME COMMENT '更新时间',
  `del_flag` TINYINT(1) DEFAULT 0 COMMENT '删除标志(0-正常,1-已删除)',
  PRIMARY KEY (`entry_id`),
  UNIQUE INDEX `uniq_employee_month_template` (`employee_id`, `salary_month`, `template_id`),
  INDEX `idx_employee_id` (`employee_id`),
  INDEX `idx_salary_month` (`salary_month`),
  INDEX `idx_template_id` (`template_id`),
  INDEX `idx_entry_status` (`entry_status`),
  INDEX `idx_del_flag` (`del_flag`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='工资录入表';


-- -------------------------------------------------------------------
-- 5. 菜单数据初始化
-- -------------------------------------------------------------------

-- 删除可能存在的旧菜单数据（按钮权限）
DELETE FROM `sys_permission` WHERE `id` IN (
  '4091', '4092', '4093', '4094', '4095', '4096', '4097',
  '4101', '4102', '4103', '4104', '4105', '4106',
  '4111', '4112', '4113', '4114', '4115', '4116', '4117'
);

-- 删除可能存在的旧菜单数据（二级菜单）
DELETE FROM `sys_permission` WHERE `id` IN ('4081', '4082', '4083');

-- 删除可能存在的旧菜单数据（一级菜单）
DELETE FROM `sys_permission` WHERE `id` = '4080';

-- 一级菜单：薪资管理
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `url`, `component`, `is_route`, `component_name`, `redirect`, `menu_type`, `perms`, `perms_type`, `sort_no`, `always_show`, `icon`, `is_leaf`, `keep_alive`, `hidden`, `hide_tab`, `description`, `create_by`, `create_time`, `update_by`, `update_time`, `del_flag`, `rule_flag`, `status`, `internal_or_external`)
VALUES ('4080', NULL, '薪资管理', '/hrm/salary', 'LAYOUT', 1, NULL, '/hrm/salary/template', 0, NULL, '1', 210, 0, 'ion:cash-outline', 0, 0, 0, 0, NULL, 'admin', NOW(), NULL, NULL, 0, 0, '1', 0);

-- 二级菜单：工资模版
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `url`, `component`, `is_route`, `component_name`, `redirect`, `menu_type`, `perms`, `perms_type`, `sort_no`, `always_show`, `icon`, `is_leaf`, `keep_alive`, `hidden`, `hide_tab`, `description`, `create_by`, `create_time`, `update_by`, `update_time`, `del_flag`, `rule_flag`, `status`, `internal_or_external`)
VALUES ('4081', '4080', '工资模版', '/hrm/salary/template', 'hrm/salary/template/HrmSalaryTemplateList', 1, 'HrmSalaryTemplateList', NULL, 1, 'hrm:salary:template:list', '1', 1, 0, 'ion:document-text-outline', 0, 1, 0, 0, NULL, 'admin', NOW(), NULL, NULL, 0, 0, '1', 0);

-- 工资模版按钮权限
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `url`, `component`, `is_route`, `component_name`, `redirect`, `menu_type`, `perms`, `perms_type`, `sort_no`, `always_show`, `icon`, `is_leaf`, `keep_alive`, `hidden`, `hide_tab`, `description`, `create_by`, `create_time`, `update_by`, `update_time`, `del_flag`, `rule_flag`, `status`, `internal_or_external`)
VALUES 
('4091', '4081', '查询', NULL, NULL, 0, NULL, NULL, 2, 'hrm:salary:template:query', '1', 1, 0, NULL, 1, 0, 0, 0, NULL, 'admin', NOW(), NULL, NULL, 0, 0, '1', 0),
('4092', '4081', '新增', NULL, NULL, 0, NULL, NULL, 2, 'hrm:salary:template:add', '1', 2, 0, NULL, 1, 0, 0, 0, NULL, 'admin', NOW(), NULL, NULL, 0, 0, '1', 0),
('4093', '4081', '编辑', NULL, NULL, 0, NULL, NULL, 2, 'hrm:salary:template:edit', '1', 3, 0, NULL, 1, 0, 0, 0, NULL, 'admin', NOW(), NULL, NULL, 0, 0, '1', 0),
('4094', '4081', '删除', NULL, NULL, 0, NULL, NULL, 2, 'hrm:salary:template:delete', '1', 4, 0, NULL, 1, 0, 0, 0, NULL, 'admin', NOW(), NULL, NULL, 0, 0, '1', 0),
('4095', '4081', '导出', NULL, NULL, 0, NULL, NULL, 2, 'hrm:salary:template:export', '1', 5, 0, NULL, 1, 0, 0, 0, NULL, 'admin', NOW(), NULL, NULL, 0, 0, '1', 0),
('4096', '4081', '导入', NULL, NULL, 0, NULL, NULL, 2, 'hrm:salary:template:import', '1', 6, 0, NULL, 1, 0, 0, 0, NULL, 'admin', NOW(), NULL, NULL, 0, 0, '1', 0),
('4097', '4081', '排序', NULL, NULL, 0, NULL, NULL, 2, 'hrm:salary:template:sort', '1', 7, 0, NULL, 1, 0, 0, 0, NULL, 'admin', NOW(), NULL, NULL, 0, 0, '1', 0);

-- 二级菜单：工资基数
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `url`, `component`, `is_route`, `component_name`, `redirect`, `menu_type`, `perms`, `perms_type`, `sort_no`, `always_show`, `icon`, `is_leaf`, `keep_alive`, `hidden`, `hide_tab`, `description`, `create_by`, `create_time`, `update_by`, `update_time`, `del_flag`, `rule_flag`, `status`, `internal_or_external`)
VALUES ('4082', '4080', '工资基数', '/hrm/salary/base', 'hrm/salary/base/HrmSalaryBaseList', 1, 'HrmSalaryBaseList', NULL, 1, 'hrm:salary:base:list', '1', 2, 0, 'ion:calculator-outline', 0, 1, 0, 0, NULL, 'admin', NOW(), NULL, NULL, 0, 0, '1', 0);

-- 工资基数按钮权限
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `url`, `component`, `is_route`, `component_name`, `redirect`, `menu_type`, `perms`, `perms_type`, `sort_no`, `always_show`, `icon`, `is_leaf`, `keep_alive`, `hidden`, `hide_tab`, `description`, `create_by`, `create_time`, `update_by`, `update_time`, `del_flag`, `rule_flag`, `status`, `internal_or_external`)
VALUES 
('4101', '4082', '查询', NULL, NULL, 0, NULL, NULL, 2, 'hrm:salary:base:query', '1', 1, 0, NULL, 1, 0, 0, 0, NULL, 'admin', NOW(), NULL, NULL, 0, 0, '1', 0),
('4102', '4082', '新增', NULL, NULL, 0, NULL, NULL, 2, 'hrm:salary:base:add', '1', 2, 0, NULL, 1, 0, 0, 0, NULL, 'admin', NOW(), NULL, NULL, 0, 0, '1', 0),
('4103', '4082', '编辑', NULL, NULL, 0, NULL, NULL, 2, 'hrm:salary:base:edit', '1', 3, 0, NULL, 1, 0, 0, 0, NULL, 'admin', NOW(), NULL, NULL, 0, 0, '1', 0),
('4104', '4082', '删除', NULL, NULL, 0, NULL, NULL, 2, 'hrm:salary:base:delete', '1', 4, 0, NULL, 1, 0, 0, 0, NULL, 'admin', NOW(), NULL, NULL, 0, 0, '1', 0),
('4105', '4082', '导出', NULL, NULL, 0, NULL, NULL, 2, 'hrm:salary:base:export', '1', 5, 0, NULL, 1, 0, 0, 0, NULL, 'admin', NOW(), NULL, NULL, 0, 0, '1', 0),
('4106', '4082', '导入', NULL, NULL, 0, NULL, NULL, 2, 'hrm:salary:base:import', '1', 6, 0, NULL, 1, 0, 0, 0, NULL, 'admin', NOW(), NULL, NULL, 0, 0, '1', 0);

-- 二级菜单：工资录入
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `url`, `component`, `is_route`, `component_name`, `redirect`, `menu_type`, `perms`, `perms_type`, `sort_no`, `always_show`, `icon`, `is_leaf`, `keep_alive`, `hidden`, `hide_tab`, `description`, `create_by`, `create_time`, `update_by`, `update_time`, `del_flag`, `rule_flag`, `status`, `internal_or_external`)
VALUES ('4083', '4080', '工资录入', '/hrm/salary/entry', 'hrm/salary/entry/HrmSalaryEntryList', 1, 'HrmSalaryEntryList', NULL, 1, 'hrm:salary:entry:list', '1', 3, 0, 'ion:create-outline', 0, 1, 0, 0, NULL, 'admin', NOW(), NULL, NULL, 0, 0, '1', 0);

-- 工资录入按钮权限
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `url`, `component`, `is_route`, `component_name`, `redirect`, `menu_type`, `perms`, `perms_type`, `sort_no`, `always_show`, `icon`, `is_leaf`, `keep_alive`, `hidden`, `hide_tab`, `description`, `create_by`, `create_time`, `update_by`, `update_time`, `del_flag`, `rule_flag`, `status`, `internal_or_external`)
VALUES 
('4111', '4083', '查询', NULL, NULL, 0, NULL, NULL, 2, 'hrm:salary:entry:query', '1', 1, 0, NULL, 1, 0, 0, 0, NULL, 'admin', NOW(), NULL, NULL, 0, 0, '1', 0),
('4112', '4083', '新增', NULL, NULL, 0, NULL, NULL, 2, 'hrm:salary:entry:add', '1', 2, 0, NULL, 1, 0, 0, 0, NULL, 'admin', NOW(), NULL, NULL, 0, 0, '1', 0),
('4113', '4083', '编辑', NULL, NULL, 0, NULL, NULL, 2, 'hrm:salary:entry:edit', '1', 3, 0, NULL, 1, 0, 0, 0, NULL, 'admin', NOW(), NULL, NULL, 0, 0, '1', 0),
('4114', '4083', '删除', NULL, NULL, 0, NULL, NULL, 2, 'hrm:salary:entry:delete', '1', 4, 0, NULL, 1, 0, 0, 0, NULL, 'admin', NOW(), NULL, NULL, 0, 0, '1', 0),
('4115', '4083', '导出', NULL, NULL, 0, NULL, NULL, 2, 'hrm:salary:entry:export', '1', 5, 0, NULL, 1, 0, 0, 0, NULL, 'admin', NOW(), NULL, NULL, 0, 0, '1', 0),
('4116', '4083', '导入', NULL, NULL, 0, NULL, NULL, 2, 'hrm:salary:entry:import', '1', 6, 0, NULL, 1, 0, 0, 0, NULL, 'admin', NOW(), NULL, NULL, 0, 0, '1', 0),
('4117', '4083', '完成录入', NULL, NULL, 0, NULL, NULL, 2, 'hrm:salary:entry:complete', '1', 7, 0, NULL, 1, 0, 0, 0, NULL, 'admin', NOW(), NULL, NULL, 0, 0, '1', 0);

-- -------------------------------------------------------------------
-- 6. 数据字典初始化
-- -------------------------------------------------------------------

-- 删除可能存在的旧字典数据
DELETE FROM `sys_dict_item` WHERE `dict_id` IN ('hrm_field_type_dict', 'hrm_entry_status_dict');
DELETE FROM `sys_dict` WHERE `id` IN ('hrm_field_type_dict', 'hrm_entry_status_dict');

-- 字段类型字典
INSERT INTO `sys_dict` (`id`, `dict_name`, `dict_code`, `description`, `del_flag`, `create_by`, `create_time`, `update_by`, `update_time`, `type`)
VALUES ('hrm_field_type_dict', '工资字段类型', 'field_type', '工资字段类型字典', 0, 'admin', NOW(), NULL, NULL, 0);

INSERT INTO `sys_dict_item` (`id`, `dict_id`, `item_text`, `item_value`, `description`, `sort_order`, `status`, `create_by`, `create_time`, `update_by`, `update_time`)
VALUES 
('hrm_field_1', 'hrm_field_type_dict', '基本项', '1', NULL, 1, 1, 'admin', NOW(), NULL, NULL),
('hrm_field_2', 'hrm_field_type_dict', '加项', '2', NULL, 2, 1, 'admin', NOW(), NULL, NULL),
('hrm_field_3', 'hrm_field_type_dict', '减项', '3', NULL, 3, 1, 'admin', NOW(), NULL, NULL);

-- 录入状态字典
INSERT INTO `sys_dict` (`id`, `dict_name`, `dict_code`, `description`, `del_flag`, `create_by`, `create_time`, `update_by`, `update_time`, `type`)
VALUES ('hrm_entry_status_dict', '工资录入状态', 'entry_status', '工资录入状态字典', 0, 'admin', NOW(), NULL, NULL, 0);

INSERT INTO `sys_dict_item` (`id`, `dict_id`, `item_text`, `item_value`, `description`, `sort_order`, `status`, `create_by`, `create_time`, `update_by`, `update_time`)
VALUES 
('hrm_entry_0', 'hrm_entry_status_dict', '未录入', '0', NULL, 1, 1, 'admin', NOW(), NULL, NULL),
('hrm_entry_1', 'hrm_entry_status_dict', '部分录入', '1', NULL, 2, 1, 'admin', NOW(), NULL, NULL),
('hrm_entry_2', 'hrm_entry_status_dict', '已完成', '2', NULL, 3, 1, 'admin', NOW(), NULL, NULL);

-- -------------------------------------------------------------------
-- 7. 初始化默认工资模版数据
-- -------------------------------------------------------------------
INSERT INTO `hrm_salary_template` (`template_id`, `template_name`, `field_name`, `field_code`, `field_type`, `display_order`, `is_required`, `calculation_formula`, `status`, `create_by`, `create_time`, `del_flag`)
VALUES 
('default_001', '默认模版', '基本工资', 'base_salary', '1', 1, '1', NULL, '1', 'admin', NOW(), 0),
('default_002', '默认模版', '岗位工资', 'post_salary', '1', 2, '1', NULL, '1', 'admin', NOW(), 0),
('default_003', '默认模版', '绩效工资', 'performance_salary', '2', 3, '0', NULL, '1', 'admin', NOW(), 0),
('default_004', '默认模版', '加班费', 'overtime_salary', '2', 4, '0', NULL, '1', 'admin', NOW(), 0),
('default_005', '默认模版', '社保', 'social_security', '3', 5, '0', NULL, '1', 'admin', NOW(), 0),
('default_006', '默认模版', '公积金', 'housing_fund', '3', 6, '0', NULL, '1', 'admin', NOW(), 0),
('default_007', '默认模版', '个税', 'income_tax', '3', 7, '0', NULL, '1', 'admin', NOW(), 0),
('default_008', '默认模版', '应发工资', 'gross_salary', '1', 8, '0', 'base_salary+post_salary+performance_salary+overtime_salary', '1', 'admin', NOW(), 0),
('default_009', '默认模版', '实发工资', 'net_salary', '1', 9, '0', 'gross_salary-social_security-housing_fund-income_tax', '1', 'admin', NOW(), 0);

