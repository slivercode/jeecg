-- ===================================================================
-- 人员信息管理系统 - 建表脚本
-- ===================================================================

-- -------------------------------------------------------------------
-- 1. hrm_employee - 人员基本信息表
-- -------------------------------------------------------------------
DROP TABLE IF EXISTS `hrm_employee`;
CREATE TABLE `hrm_employee` (
  `employee_id` VARCHAR(32) NOT NULL COMMENT '员工主键ID',
  `comp_id` VARCHAR(32) COMMENT '企业ID',
  `staff_name` VARCHAR(50) NOT NULL COMMENT '姓名',
  `sex` VARCHAR(2) NOT NULL COMMENT '性别(1-男,2-女)',
  `birthday` DATE NOT NULL COMMENT '出生日期',
  `card_type` VARCHAR(20) NOT NULL COMMENT '证件类型',
  `card_id` VARCHAR(50) COMMENT '证件号码',
  `mobile` VARCHAR(20) COMMENT '手机号码',
  `household_province` VARCHAR(50) COMMENT '户籍省份',
  `household_city` VARCHAR(50) COMMENT '户籍城市',
  `household_district` VARCHAR(50) COMMENT '户籍区县',
  `household_address` VARCHAR(200) COMMENT '户籍详细地址',
  `residence_province` VARCHAR(50) COMMENT '居住省份',
  `residence_city` VARCHAR(50) COMMENT '居住城市',
  `residence_district` VARCHAR(50) COMMENT '居住区县',
  `residence_address` VARCHAR(200) COMMENT '居住详细地址',
  `education` VARCHAR(20) COMMENT '学历',
  `major` VARCHAR(100) COMMENT '专业',
  `graduation_school` VARCHAR(100) COMMENT '毕业院校',
  `title` VARCHAR(50) COMMENT '职称',
  `create_by` VARCHAR(32) COMMENT '创建人',
  `create_time` DATETIME COMMENT '创建时间',
  `update_by` VARCHAR(32) COMMENT '更新人',
  `update_time` DATETIME COMMENT '更新时间',
  `del_flag` TINYINT(1) DEFAULT 0 COMMENT '删除标志(0-正常,1-已删除)',
  PRIMARY KEY (`employee_id`),
  INDEX `idx_staff_name` (`staff_name`),
  INDEX `idx_mobile` (`mobile`),
  INDEX `idx_del_flag` (`del_flag`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='人员基本信息表';

-- -------------------------------------------------------------------
-- 2. hrm_employed_info - 人员受雇信息表
-- -------------------------------------------------------------------
DROP TABLE IF EXISTS `hrm_employed_info`;
CREATE TABLE `hrm_employed_info` (
  `id` VARCHAR(32) NOT NULL COMMENT '主键ID',
  `employee_id` VARCHAR(32) NOT NULL COMMENT '员工ID(关联hrm_employee)',
  `org_id` VARCHAR(32) COMMENT '组织ID',
  `job_no` VARCHAR(50) COMMENT '员工工号',
  `job_mail` VARCHAR(100) COMMENT '公司邮箱',
  `job_start_date` DATE COMMENT '入职日期',
  `job_end_date` DATE COMMENT '离职日期',
  `leave_reason` VARCHAR(500) COMMENT '离职原因',
  `staff_emp_type` VARCHAR(20) COMMENT '就职形态(1-全职,2-兼职,3-实习)',
  `status_staff` VARCHAR(2) DEFAULT '1' COMMENT '在职状态(1-在职,2-离职)',
  `social_security_flag` VARCHAR(2) COMMENT '是否停办社保(0-否,1-是)',
  `social_security_date` DATE COMMENT '社保停办日期',
  `create_by` VARCHAR(32) COMMENT '创建人',
  `create_time` DATETIME COMMENT '创建时间',
  `update_by` VARCHAR(32) COMMENT '更新人',
  `update_time` DATETIME COMMENT '更新时间',
  `del_flag` TINYINT(1) DEFAULT 0 COMMENT '删除标志(0-正常,1-已删除)',
  PRIMARY KEY (`id`),
  UNIQUE INDEX `uniq_employee_id` (`employee_id`),
  INDEX `idx_job_no` (`job_no`),
  INDEX `idx_status_staff` (`status_staff`),
  INDEX `idx_del_flag` (`del_flag`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='人员受雇信息表';

-- -------------------------------------------------------------------
-- 3. 菜单数据初始化
-- -------------------------------------------------------------------

-- 删除可能存在的旧菜单数据（按钮权限）
DELETE FROM `sys_permission` WHERE `id` IN ('4062', '4063', '4064', '4065', '4066', '4067', '4068');

-- 删除可能存在的旧菜单数据（二级菜单）
DELETE FROM `sys_permission` WHERE `id` = '4061';

-- 删除可能存在的旧菜单数据（一级菜单）
DELETE FROM `sys_permission` WHERE `id` = '4060';

-- 一级菜单：人员管理
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `url`, `component`, `is_route`, `component_name`, `redirect`, `menu_type`, `perms`, `perms_type`, `sort_no`, `always_show`, `icon`, `is_leaf`, `keep_alive`, `hidden`, `hide_tab`, `description`, `create_by`, `create_time`, `update_by`, `update_time`, `del_flag`, `rule_flag`, `status`, `internal_or_external`)
VALUES ('4060', NULL, '人员管理', '/hrm', 'LAYOUT', 1, NULL, '/hrm/employee', 0, NULL, '1', 200, 0, 'ion:people-outline', 0, 0, 0, 0, NULL, 'admin', NOW(), NULL, NULL, 0, 0, '1', 0);

-- 二级菜单：人员基本信息
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `url`, `component`, `is_route`, `component_name`, `redirect`, `menu_type`, `perms`, `perms_type`, `sort_no`, `always_show`, `icon`, `is_leaf`, `keep_alive`, `hidden`, `hide_tab`, `description`, `create_by`, `create_time`, `update_by`, `update_time`, `del_flag`, `rule_flag`, `status`, `internal_or_external`)
VALUES ('4061', '4060', '人员基本信息', '/hrm/employee', 'hrm/employee/HrmEmployeeList', 1, 'HrmEmployeeList', NULL, 1, 'hrm:employee:list', '1', 1, 0, 'ion:person-outline', 0, 1, 0, 0, NULL, 'admin', NOW(), NULL, NULL, 0, 0, '1', 0);

-- 按钮权限：查询
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `url`, `component`, `is_route`, `component_name`, `redirect`, `menu_type`, `perms`, `perms_type`, `sort_no`, `always_show`, `icon`, `is_leaf`, `keep_alive`, `hidden`, `hide_tab`, `description`, `create_by`, `create_time`, `update_by`, `update_time`, `del_flag`, `rule_flag`, `status`, `internal_or_external`)
VALUES ('4062', '4061', '查询', NULL, NULL, 0, NULL, NULL, 2, 'hrm:employee:query', '1', 1, 0, NULL, 1, 0, 0, 0, NULL, 'admin', NOW(), NULL, NULL, 0, 0, '1', 0);

-- 按钮权限：新增
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `url`, `component`, `is_route`, `component_name`, `redirect`, `menu_type`, `perms`, `perms_type`, `sort_no`, `always_show`, `icon`, `is_leaf`, `keep_alive`, `hidden`, `hide_tab`, `description`, `create_by`, `create_time`, `update_by`, `update_time`, `del_flag`, `rule_flag`, `status`, `internal_or_external`)
VALUES ('4063', '4061', '新增', NULL, NULL, 0, NULL, NULL, 2, 'hrm:employee:add', '1', 2, 0, NULL, 1, 0, 0, 0, NULL, 'admin', NOW(), NULL, NULL, 0, 0, '1', 0);

-- 按钮权限：编辑
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `url`, `component`, `is_route`, `component_name`, `redirect`, `menu_type`, `perms`, `perms_type`, `sort_no`, `always_show`, `icon`, `is_leaf`, `keep_alive`, `hidden`, `hide_tab`, `description`, `create_by`, `create_time`, `update_by`, `update_time`, `del_flag`, `rule_flag`, `status`, `internal_or_external`)
VALUES ('4064', '4061', '编辑', NULL, NULL, 0, NULL, NULL, 2, 'hrm:employee:edit', '1', 3, 0, NULL, 1, 0, 0, 0, NULL, 'admin', NOW(), NULL, NULL, 0, 0, '1', 0);

-- 按钮权限：删除
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `url`, `component`, `is_route`, `component_name`, `redirect`, `menu_type`, `perms`, `perms_type`, `sort_no`, `always_show`, `icon`, `is_leaf`, `keep_alive`, `hidden`, `hide_tab`, `description`, `create_by`, `create_time`, `update_by`, `update_time`, `del_flag`, `rule_flag`, `status`, `internal_or_external`)
VALUES ('4065', '4061', '删除', NULL, NULL, 0, NULL, NULL, 2, 'hrm:employee:delete', '1', 4, 0, NULL, 1, 0, 0, 0, NULL, 'admin', NOW(), NULL, NULL, 0, 0, '1', 0);

-- 按钮权限：导出
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `url`, `component`, `is_route`, `component_name`, `redirect`, `menu_type`, `perms`, `perms_type`, `sort_no`, `always_show`, `icon`, `is_leaf`, `keep_alive`, `hidden`, `hide_tab`, `description`, `create_by`, `create_time`, `update_by`, `update_time`, `del_flag`, `rule_flag`, `status`, `internal_or_external`)
VALUES ('4066', '4061', '导出', NULL, NULL, 0, NULL, NULL, 2, 'hrm:employee:export', '1', 5, 0, NULL, 1, 0, 0, 0, NULL, 'admin', NOW(), NULL, NULL, 0, 0, '1', 0);

-- 按钮权限：导入
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `url`, `component`, `is_route`, `component_name`, `redirect`, `menu_type`, `perms`, `perms_type`, `sort_no`, `always_show`, `icon`, `is_leaf`, `keep_alive`, `hidden`, `hide_tab`, `description`, `create_by`, `create_time`, `update_by`, `update_time`, `del_flag`, `rule_flag`, `status`, `internal_or_external`)
VALUES ('4067', '4061', '导入', NULL, NULL, 0, NULL, NULL, 2, 'hrm:employee:import', '1', 6, 0, NULL, 1, 0, 0, 0, NULL, 'admin', NOW(), NULL, NULL, 0, 0, '1', 0);

-- 按钮权限：离职
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `url`, `component`, `is_route`, `component_name`, `redirect`, `menu_type`, `perms`, `perms_type`, `sort_no`, `always_show`, `icon`, `is_leaf`, `keep_alive`, `hidden`, `hide_tab`, `description`, `create_by`, `create_time`, `update_by`, `update_time`, `del_flag`, `rule_flag`, `status`, `internal_or_external`)
VALUES ('4068', '4061', '离职', NULL, NULL, 0, NULL, NULL, 2, 'hrm:employee:leave', '1', 7, 0, NULL, 1, 0, 0, 0, NULL, 'admin', NOW(), NULL, NULL, 0, 0, '1', 0);

-- -------------------------------------------------------------------
-- 4. 数据字典初始化
-- -------------------------------------------------------------------

-- 删除可能存在的旧字典数据
DELETE FROM `sys_dict_item` WHERE `dict_id` IN ('hrm_sex_dict', 'hrm_card_type_dict', 'hrm_education_dict', 'hrm_emp_type_dict', 'hrm_status_staff_dict');
DELETE FROM `sys_dict` WHERE `id` IN ('hrm_sex_dict', 'hrm_card_type_dict', 'hrm_education_dict', 'hrm_emp_type_dict', 'hrm_status_staff_dict');

-- 性别字典
INSERT INTO `sys_dict` (`id`, `dict_name`, `dict_code`, `description`, `del_flag`, `create_by`, `create_time`, `update_by`, `update_time`, `type`)
VALUES ('hrm_sex_dict', '性别', 'sex', '性别字典', 0, 'admin', NOW(), NULL, NULL, 0);

INSERT INTO `sys_dict_item` (`id`, `dict_id`, `item_text`, `item_value`, `description`, `sort_order`, `status`, `create_by`, `create_time`, `update_by`, `update_time`)
VALUES ('hrm_sex_1', 'hrm_sex_dict', '男', '1', NULL, 1, 1, 'admin', NOW(), NULL, NULL);

INSERT INTO `sys_dict_item` (`id`, `dict_id`, `item_text`, `item_value`, `description`, `sort_order`, `status`, `create_by`, `create_time`, `update_by`, `update_time`)
VALUES ('hrm_sex_2', 'hrm_sex_dict', '女', '2', NULL, 2, 1, 'admin', NOW(), NULL, NULL);

-- 证件类型字典
INSERT INTO `sys_dict` (`id`, `dict_name`, `dict_code`, `description`, `del_flag`, `create_by`, `create_time`, `update_by`, `update_time`, `type`)
VALUES ('hrm_card_type_dict', '证件类型', 'card_type', '证件类型字典', 0, 'admin', NOW(), NULL, NULL, 0);

INSERT INTO `sys_dict_item` (`id`, `dict_id`, `item_text`, `item_value`, `description`, `sort_order`, `status`, `create_by`, `create_time`, `update_by`, `update_time`)
VALUES ('hrm_card_1', 'hrm_card_type_dict', '身份证', 'ID_CARD', NULL, 1, 1, 'admin', NOW(), NULL, NULL);

INSERT INTO `sys_dict_item` (`id`, `dict_id`, `item_text`, `item_value`, `description`, `sort_order`, `status`, `create_by`, `create_time`, `update_by`, `update_time`)
VALUES ('hrm_card_2', 'hrm_card_type_dict', '护照', 'PASSPORT', NULL, 2, 1, 'admin', NOW(), NULL, NULL);

INSERT INTO `sys_dict_item` (`id`, `dict_id`, `item_text`, `item_value`, `description`, `sort_order`, `status`, `create_by`, `create_time`, `update_by`, `update_time`)
VALUES ('hrm_card_3', 'hrm_card_type_dict', '其他', 'OTHER', NULL, 3, 1, 'admin', NOW(), NULL, NULL);

-- 学历字典
INSERT INTO `sys_dict` (`id`, `dict_name`, `dict_code`, `description`, `del_flag`, `create_by`, `create_time`, `update_by`, `update_time`, `type`)
VALUES ('hrm_education_dict', '学历', 'education', '学历字典', 0, 'admin', NOW(), NULL, NULL, 0);

INSERT INTO `sys_dict_item` (`id`, `dict_id`, `item_text`, `item_value`, `description`, `sort_order`, `status`, `create_by`, `create_time`, `update_by`, `update_time`)
VALUES ('hrm_edu_1', 'hrm_education_dict', '小学', 'PRIMARY', NULL, 1, 1, 'admin', NOW(), NULL, NULL);

INSERT INTO `sys_dict_item` (`id`, `dict_id`, `item_text`, `item_value`, `description`, `sort_order`, `status`, `create_by`, `create_time`, `update_by`, `update_time`)
VALUES ('hrm_edu_2', 'hrm_education_dict', '初中', 'JUNIOR', NULL, 2, 1, 'admin', NOW(), NULL, NULL);

INSERT INTO `sys_dict_item` (`id`, `dict_id`, `item_text`, `item_value`, `description`, `sort_order`, `status`, `create_by`, `create_time`, `update_by`, `update_time`)
VALUES ('hrm_edu_3', 'hrm_education_dict', '高中', 'SENIOR', NULL, 3, 1, 'admin', NOW(), NULL, NULL);

INSERT INTO `sys_dict_item` (`id`, `dict_id`, `item_text`, `item_value`, `description`, `sort_order`, `status`, `create_by`, `create_time`, `update_by`, `update_time`)
VALUES ('hrm_edu_4', 'hrm_education_dict', '大专', 'COLLEGE', NULL, 4, 1, 'admin', NOW(), NULL, NULL);

INSERT INTO `sys_dict_item` (`id`, `dict_id`, `item_text`, `item_value`, `description`, `sort_order`, `status`, `create_by`, `create_time`, `update_by`, `update_time`)
VALUES ('hrm_edu_5', 'hrm_education_dict', '本科', 'BACHELOR', NULL, 5, 1, 'admin', NOW(), NULL, NULL);

INSERT INTO `sys_dict_item` (`id`, `dict_id`, `item_text`, `item_value`, `description`, `sort_order`, `status`, `create_by`, `create_time`, `update_by`, `update_time`)
VALUES ('hrm_edu_6', 'hrm_education_dict', '硕士', 'MASTER', NULL, 6, 1, 'admin', NOW(), NULL, NULL);

INSERT INTO `sys_dict_item` (`id`, `dict_id`, `item_text`, `item_value`, `description`, `sort_order`, `status`, `create_by`, `create_time`, `update_by`, `update_time`)
VALUES ('hrm_edu_7', 'hrm_education_dict', '博士', 'DOCTOR', NULL, 7, 1, 'admin', NOW(), NULL, NULL);

-- 就职形态字典
INSERT INTO `sys_dict` (`id`, `dict_name`, `dict_code`, `description`, `del_flag`, `create_by`, `create_time`, `update_by`, `update_time`, `type`)
VALUES ('hrm_emp_type_dict', '就职形态', 'staff_emp_type', '就职形态字典', 0, 'admin', NOW(), NULL, NULL, 0);

INSERT INTO `sys_dict_item` (`id`, `dict_id`, `item_text`, `item_value`, `description`, `sort_order`, `status`, `create_by`, `create_time`, `update_by`, `update_time`)
VALUES ('hrm_emp_1', 'hrm_emp_type_dict', '全职', '1', NULL, 1, 1, 'admin', NOW(), NULL, NULL);

INSERT INTO `sys_dict_item` (`id`, `dict_id`, `item_text`, `item_value`, `description`, `sort_order`, `status`, `create_by`, `create_time`, `update_by`, `update_time`)
VALUES ('hrm_emp_2', 'hrm_emp_type_dict', '兼职', '2', NULL, 2, 1, 'admin', NOW(), NULL, NULL);

INSERT INTO `sys_dict_item` (`id`, `dict_id`, `item_text`, `item_value`, `description`, `sort_order`, `status`, `create_by`, `create_time`, `update_by`, `update_time`)
VALUES ('hrm_emp_3', 'hrm_emp_type_dict', '实习', '3', NULL, 3, 1, 'admin', NOW(), NULL, NULL);

-- 在职状态字典
INSERT INTO `sys_dict` (`id`, `dict_name`, `dict_code`, `description`, `del_flag`, `create_by`, `create_time`, `update_by`, `update_time`, `type`)
VALUES ('hrm_status_staff_dict', '在职状态', 'status_staff', '在职状态字典', 0, 'admin', NOW(), NULL, NULL, 0);

INSERT INTO `sys_dict_item` (`id`, `dict_id`, `item_text`, `item_value`, `description`, `sort_order`, `status`, `create_by`, `create_time`, `update_by`, `update_time`)
VALUES ('hrm_status_1', 'hrm_status_staff_dict', '在职', '1', NULL, 1, 1, 'admin', NOW(), NULL, NULL);

INSERT INTO `sys_dict_item` (`id`, `dict_id`, `item_text`, `item_value`, `description`, `sort_order`, `status`, `create_by`, `create_time`, `update_by`, `update_time`)
VALUES ('hrm_status_2', 'hrm_status_staff_dict', '离职', '2', NULL, 2, 1, 'admin', NOW(), NULL, NULL);

