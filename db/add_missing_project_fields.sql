-- ===================================================================
-- 为 prj_project 表添加缺失的字段
-- ===================================================================
-- 说明: 实体类中定义了这些字段，但数据库表中缺少
-- 版本: v1.0.3
-- 日期: 2025-10-29
-- ===================================================================

USE jeecgboot;

SET @dbname = DATABASE();
SET @tablename = 'prj_project';

-- -------------------------------------------------------------------
-- 1. 添加组织ID字段
-- -------------------------------------------------------------------
SET @columnname = 'org_id';
SET @preparedStatement = (SELECT IF(
  (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
   WHERE TABLE_SCHEMA = @dbname
     AND TABLE_NAME = @tablename
     AND COLUMN_NAME = @columnname
  ) > 0,
  "SELECT '字段已存在: org_id' AS note",
  "ALTER TABLE prj_project ADD COLUMN org_id VARCHAR(32) DEFAULT NULL COMMENT '组织ID' AFTER project_id"
));
PREPARE alterIfNotExists FROM @preparedStatement;
EXECUTE alterIfNotExists;
DEALLOCATE PREPARE alterIfNotExists;

-- -------------------------------------------------------------------
-- 2. 添加客户名称字段
-- -------------------------------------------------------------------
SET @columnname = 'customer_name';
SET @preparedStatement = (SELECT IF(
  (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
   WHERE TABLE_SCHEMA = @dbname
     AND TABLE_NAME = @tablename
     AND COLUMN_NAME = @columnname
  ) > 0,
  "SELECT '字段已存在: customer_name' AS note",
  "ALTER TABLE prj_project ADD COLUMN customer_name VARCHAR(100) DEFAULT NULL COMMENT '客户名称' AFTER project_type"
));
PREPARE alterIfNotExists FROM @preparedStatement;
EXECUTE alterIfNotExists;
DEALLOCATE PREPARE alterIfNotExists;

-- -------------------------------------------------------------------
-- 3. 添加/修改项目描述字段
-- -------------------------------------------------------------------
SET @columnname = 'project_desc';
SET @preparedStatement = (SELECT IF(
  (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
   WHERE TABLE_SCHEMA = @dbname
     AND TABLE_NAME = @tablename
     AND COLUMN_NAME = @columnname
  ) > 0,
  "SELECT '字段已存在: project_desc' AS note",
  "ALTER TABLE prj_project ADD COLUMN project_desc VARCHAR(500) DEFAULT NULL COMMENT '项目描述' AFTER customer_name"
));
PREPARE alterIfNotExists FROM @preparedStatement;
EXECUTE alterIfNotExists;
DEALLOCATE PREPARE alterIfNotExists;

-- 如果有旧的description字段，复制数据到project_desc
SET @oldColumnExists = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
   WHERE TABLE_SCHEMA = @dbname AND TABLE_NAME = @tablename AND COLUMN_NAME = 'description');
SET @newColumnExists = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
   WHERE TABLE_SCHEMA = @dbname AND TABLE_NAME = @tablename AND COLUMN_NAME = 'project_desc');
   
SET @preparedStatement = (SELECT IF(
  @oldColumnExists > 0 AND @newColumnExists > 0,
  "UPDATE prj_project SET project_desc = description WHERE project_desc IS NULL",
  "SELECT '无需复制数据' AS note"
));
PREPARE updateIfBothExist FROM @preparedStatement;
EXECUTE updateIfBothExist;
DEALLOCATE PREPARE updateIfBothExist;

-- -------------------------------------------------------------------
-- 4. 添加结束日期字段
-- -------------------------------------------------------------------
SET @columnname = 'end_date';
SET @preparedStatement = (SELECT IF(
  (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
   WHERE TABLE_SCHEMA = @dbname
     AND TABLE_NAME = @tablename
     AND COLUMN_NAME = @columnname
  ) > 0,
  "SELECT '字段已存在: end_date' AS note",
  "ALTER TABLE prj_project ADD COLUMN end_date DATE DEFAULT NULL COMMENT '项目结束日期' AFTER start_date"
));
PREPARE alterIfNotExists FROM @preparedStatement;
EXECUTE alterIfNotExists;
DEALLOCATE PREPARE alterIfNotExists;

-- -------------------------------------------------------------------
-- 5. 添加预算金额字段
-- -------------------------------------------------------------------
SET @columnname = 'budget_amount';
SET @preparedStatement = (SELECT IF(
  (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
   WHERE TABLE_SCHEMA = @dbname
     AND TABLE_NAME = @tablename
     AND COLUMN_NAME = @columnname
  ) > 0,
  "SELECT '字段已存在: budget_amount' AS note",
  "ALTER TABLE prj_project ADD COLUMN budget_amount DECIMAL(15,2) DEFAULT NULL COMMENT '预算金额' AFTER end_date"
));
PREPARE alterIfNotExists FROM @preparedStatement;
EXECUTE alterIfNotExists;
DEALLOCATE PREPARE alterIfNotExists;

-- -------------------------------------------------------------------
-- 6. 添加实际成本字段
-- -------------------------------------------------------------------
SET @columnname = 'actual_cost';
SET @preparedStatement = (SELECT IF(
  (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
   WHERE TABLE_SCHEMA = @dbname
     AND TABLE_NAME = @tablename
     AND COLUMN_NAME = @columnname
  ) > 0,
  "SELECT '字段已存在: actual_cost' AS note",
  "ALTER TABLE prj_project ADD COLUMN actual_cost DECIMAL(15,2) DEFAULT NULL COMMENT '实际成本' AFTER budget_amount"
));
PREPARE alterIfNotExists FROM @preparedStatement;
EXECUTE alterIfNotExists;
DEALLOCATE PREPARE alterIfNotExists;

-- -------------------------------------------------------------------
-- 7. 添加备注字段
-- -------------------------------------------------------------------
SET @columnname = 'remark';
SET @preparedStatement = (SELECT IF(
  (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
   WHERE TABLE_SCHEMA = @dbname
     AND TABLE_NAME = @tablename
     AND COLUMN_NAME = @columnname
  ) > 0,
  "SELECT '字段已存在: remark' AS note",
  "ALTER TABLE prj_project ADD COLUMN remark VARCHAR(500) DEFAULT NULL COMMENT '备注' AFTER actual_cost"
));
PREPARE alterIfNotExists FROM @preparedStatement;
EXECUTE alterIfNotExists;
DEALLOCATE PREPARE alterIfNotExists;

-- -------------------------------------------------------------------
-- 8. 添加创建人ID字段
-- -------------------------------------------------------------------
SET @columnname = 'create_user_id';
SET @preparedStatement = (SELECT IF(
  (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
   WHERE TABLE_SCHEMA = @dbname
     AND TABLE_NAME = @tablename
     AND COLUMN_NAME = @columnname
  ) > 0,
  "SELECT '字段已存在: create_user_id' AS note",
  "ALTER TABLE prj_project ADD COLUMN create_user_id VARCHAR(32) DEFAULT NULL COMMENT '创建人ID' AFTER remark"
));
PREPARE alterIfNotExists FROM @preparedStatement;
EXECUTE alterIfNotExists;
DEALLOCATE PREPARE alterIfNotExists;

-- -------------------------------------------------------------------
-- 9. 添加修改人ID字段
-- -------------------------------------------------------------------
SET @columnname = 'modify_user_id';
SET @preparedStatement = (SELECT IF(
  (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
   WHERE TABLE_SCHEMA = @dbname
     AND TABLE_NAME = @tablename
     AND COLUMN_NAME = @columnname
  ) > 0,
  "SELECT '字段已存在: modify_user_id' AS note",
  "ALTER TABLE prj_project ADD COLUMN modify_user_id VARCHAR(32) DEFAULT NULL COMMENT '修改人ID' AFTER create_time"
));
PREPARE alterIfNotExists FROM @preparedStatement;
EXECUTE alterIfNotExists;
DEALLOCATE PREPARE alterIfNotExists;

-- -------------------------------------------------------------------
-- 10. 添加修改时间字段
-- -------------------------------------------------------------------
SET @columnname = 'modify_time';
SET @preparedStatement = (SELECT IF(
  (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
   WHERE TABLE_SCHEMA = @dbname
     AND TABLE_NAME = @tablename
     AND COLUMN_NAME = @columnname
  ) > 0,
  "SELECT '字段已存在: modify_time' AS note",
  "ALTER TABLE prj_project ADD COLUMN modify_time DATETIME DEFAULT NULL COMMENT '修改时间' AFTER modify_user_id"
));
PREPARE alterIfNotExists FROM @preparedStatement;
EXECUTE alterIfNotExists;
DEALLOCATE PREPARE alterIfNotExists;

-- -------------------------------------------------------------------
-- 11. 添加索引
-- -------------------------------------------------------------------
-- 组织ID索引
SET @preparedStatement = (SELECT IF(
  (SELECT COUNT(*) FROM INFORMATION_SCHEMA.STATISTICS
   WHERE TABLE_SCHEMA = @dbname
     AND TABLE_NAME = @tablename
     AND INDEX_NAME = 'idx_org_id'
  ) > 0,
  "SELECT '索引已存在: idx_org_id' AS note",
  "ALTER TABLE prj_project ADD INDEX idx_org_id (org_id)"
));
PREPARE alterIfNotExists FROM @preparedStatement;
EXECUTE alterIfNotExists;
DEALLOCATE PREPARE alterIfNotExists;

-- 客户名称索引
SET @preparedStatement = (SELECT IF(
  (SELECT COUNT(*) FROM INFORMATION_SCHEMA.STATISTICS
   WHERE TABLE_SCHEMA = @dbname
     AND TABLE_NAME = @tablename
     AND INDEX_NAME = 'idx_customer_name'
  ) > 0,
  "SELECT '索引已存在: idx_customer_name' AS note",
  "ALTER TABLE prj_project ADD INDEX idx_customer_name (customer_name)"
));
PREPARE alterIfNotExists FROM @preparedStatement;
EXECUTE alterIfNotExists;
DEALLOCATE PREPARE alterIfNotExists;

-- -------------------------------------------------------------------
-- 12. 显示当前表结构
-- -------------------------------------------------------------------
SELECT '======================================' AS '';
SELECT '表结构更新完成！' AS '状态';
SELECT '======================================' AS '';

SELECT 
    COLUMN_NAME AS '字段名',
    COLUMN_TYPE AS '字段类型',
    IS_NULLABLE AS '允许空',
    COLUMN_DEFAULT AS '默认值',
    COLUMN_COMMENT AS '注释'
FROM INFORMATION_SCHEMA.COLUMNS
WHERE TABLE_SCHEMA = @dbname
  AND TABLE_NAME = @tablename
ORDER BY ORDINAL_POSITION;

SELECT '' AS '';
SELECT '请重启后端服务使更改生效！' AS '重要提示';
