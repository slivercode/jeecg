# prj_project.sql 脚本修复说明

## ❌ 原问题

执行 `prj_project.sql` 脚本时报错：

```
[ERR] 1146 - Table 'jeecg-boot.prj_project' doesn't exist
```

## 🔍 问题分析

**根本原因**：脚本中缺少 `prj_project` 表的创建语句

原脚本的逻辑错误：
1. ❌ 直接创建了 `prj_project_member` 表（需要关联 `prj_project` 表）
2. ❌ 试图用 `ALTER TABLE` 向不存在的 `prj_project` 表添加字段
3. ❌ 假设 `prj_project` 表已经存在，只需要扩展字段

## ✅ 修复内容

### 1. 添加 `prj_project` 表的完整创建语句

```sql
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
```

### 2. 调整表创建顺序

修复后的顺序：
1. ✅ **prj_project** - 项目基本信息表（主表）
2. ✅ **prj_project_member** - 项目人员关系表（关联表）
3. ✅ **v_project_member_info** - 视图（依赖前两个表）

### 3. 删除不必要的动态ALTER语句

原脚本中用于动态添加字段的复杂 `PREPARE` 语句已被删除，因为：
- 现在是完整创建表，不需要动态判断字段是否存在
- 简化了脚本逻辑
- 提高了执行效率

## 📊 修复后的脚本结构

```
prj_project.sql
│
├── 1. prj_project 表 (新建) ✅
│   ├── 基础字段 (project_id, project_no, project_name...)
│   ├── 扩展字段 (project_status, project_manager, project_type)
│   └── 索引和约束
│
├── 2. prj_project_member 表 (新建) ✅
│   ├── 成员关系字段
│   └── 索引和约束
│
├── 3. v_project_member_info 视图 (新建) ✅
│   └── 关联查询 prj_project + prj_project_member + hrm_employee
│
├── 4. 数据字典初始化 ✅
│   ├── 项目状态 (project_status)
│   ├── 项目类型 (project_type)
│   └── 项目角色 (project_role_type)
│
└── 5. 菜单权限初始化 ✅
    ├── 一级菜单: 项目管理 (5009)
    ├── 二级菜单: 项目列表 (5010) + 项目人员管理 (5011)
    └── 按钮权限 (5012-5025)
```

## 🚀 如何使用修复后的脚本

### 方法一：命令行执行（推荐）

```bash
# Windows
cd jeecg-boot\db
mysql -u root -p jeecgboot < prj_project.sql

# Linux/Mac
cd jeecg-boot/db
mysql -u root -p jeecgboot < prj_project.sql
```

### 方法二：Navicat/DBeaver等工具

1. 打开 `prj_project.sql` 文件
2. 连接到 `jeecgboot` 数据库
3. 执行整个脚本

## ✅ 验证脚本执行成功

执行以下SQL验证：

```sql
-- 1. 检查表是否创建成功
SHOW TABLES LIKE 'prj_%';
-- 应该返回：prj_project, prj_project_member

-- 2. 检查视图是否创建成功
SHOW FULL TABLES WHERE TABLE_TYPE = 'VIEW' AND Tables_in_jeecgboot LIKE 'v_project%';
-- 应该返回：v_project_member_info

-- 3. 检查prj_project表结构
DESC prj_project;
-- 应该包含所有字段，包括 project_status, project_manager, project_type

-- 4. 检查数据字典
SELECT dict_name, dict_code 
FROM sys_dict 
WHERE dict_code IN ('project_status', 'project_type', 'project_role_type');
-- 应该返回3条记录

-- 5. 检查菜单权限
SELECT id, name, url, parent_id 
FROM sys_permission 
WHERE id BETWEEN '5009' AND '5025'
ORDER BY id;
-- 应该返回17条记录
```

## 📝 数据库表字段说明

### prj_project (项目基本信息表)

| 字段名 | 类型 | 说明 |
|--------|------|------|
| project_id | VARCHAR(32) | 主键ID |
| project_no | VARCHAR(50) | 项目编号（唯一） |
| project_name | VARCHAR(200) | 项目名称（必填） |
| description | VARCHAR(500) | 项目描述 |
| start_date | DATE | 开始日期 |
| end_date | DATE | 结束日期 |
| project_status | VARCHAR(10) | 项目状态（默认'20'进行中） |
| project_manager | VARCHAR(32) | 项目经理ID（关联hrm_employee） |
| project_type | VARCHAR(20) | 项目类型 |
| create_by | VARCHAR(50) | 创建人 |
| create_time | DATETIME | 创建时间 |
| update_by | VARCHAR(50) | 更新人 |
| update_time | DATETIME | 更新时间 |
| del_flag | TINYINT(1) | 删除标志（0-正常,1-已删除） |

### prj_project_member (项目人员关系表)

| 字段名 | 类型 | 说明 |
|--------|------|------|
| member_id | VARCHAR(32) | 主键ID |
| org_id | VARCHAR(32) | 组织ID |
| project_id | VARCHAR(32) | 项目ID（关联prj_project） |
| employee_id | VARCHAR(32) | 员工ID（关联hrm_employee） |
| role_type | VARCHAR(20) | 项目角色 |
| join_date | DATE | 加入日期 |
| leave_date | DATE | 离开日期 |
| work_ratio | DECIMAL(5,2) | 工作占比(%) |
| member_status | VARCHAR(10) | 成员状态（默认'1'在项目中） |
| remark | VARCHAR(500) | 备注 |
| create_user_id | VARCHAR(32) | 创建人 |
| create_time | DATETIME | 创建时间 |
| modify_user_id | VARCHAR(32) | 修改人 |
| modify_time | DATETIME | 修改时间 |
| del_flag | TINYINT(1) | 删除标志（0-正常,1-已删除） |

## 🔄 版本历史

### v1.0.1 (2025-10-29)
- ✅ 修复：添加 `prj_project` 表的完整创建语句
- ✅ 优化：调整表创建顺序（主表优先）
- ✅ 简化：移除不必要的动态ALTER语句
- ✅ 完善：添加所有必要的索引和约束

### v1.0.0 (2025-10-29)
- ❌ 初始版本（存在致命错误）

## ⚠️ 注意事项

1. **执行前备份数据库**
   ```bash
   mysqldump -u root -p jeecgboot > backup_$(date +%Y%m%d_%H%M%S).sql
   ```

2. **确保依赖表存在**
   - `hrm_employee` (员工表)
   - `hrm_dept` (部门表)
   - `hrm_employed_info` (员工就职信息表)

3. **检查ID冲突**
   - 执行前运行 `check_duplicate_ids.sql` 检查菜单ID
   - 确保 5009-5025 范围未被占用

4. **字符集和排序规则**
   - 使用 utf8mb4 字符集
   - 支持存储emoji和特殊字符

## 🔗 相关文档

- [项目管理模块-README.md](../../项目管理模块-README.md)
- [ID检查说明.md](./ID检查说明.md)
- [check_duplicate_ids.sql](./check_duplicate_ids.sql)

## 📞 技术支持

如有问题，请查阅相关文档或提交issue。




