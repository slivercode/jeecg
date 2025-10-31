-- ===================================================================
-- 部门管理模块 - 添加缺失字段
-- ===================================================================

USE `jeecg-boot`;

-- 检查字段是否已存在，如果不存在则添加
SET @dbname = DATABASE();
SET @tablename = 'hrm_dept';
SET @columnname = 'dept_code';
SET @preparedStatement = (SELECT IF(
  (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
   WHERE (table_name = @tablename)
   AND (table_schema = @dbname)
   AND (column_name = @columnname)) > 0,
  'SELECT ''dept_code already exists'' AS message;',
  'ALTER TABLE `hrm_dept` ADD COLUMN `dept_code` VARCHAR(64) COMMENT ''部门编码'' AFTER `dept_name`;'
));
PREPARE alterStatement FROM @preparedStatement;
EXECUTE alterStatement;
DEALLOCATE PREPARE alterStatement;

-- 添加 dept_order 字段
SET @columnname = 'dept_order';
SET @preparedStatement = (SELECT IF(
  (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
   WHERE (table_name = @tablename)
   AND (table_schema = @dbname)
   AND (column_name = @columnname)) > 0,
  'SELECT ''dept_order already exists'' AS message;',
  'ALTER TABLE `hrm_dept` ADD COLUMN `dept_order` INT(11) DEFAULT 0 COMMENT ''排序'' AFTER `dept_code`;'
));
PREPARE alterStatement FROM @preparedStatement;
EXECUTE alterStatement;
DEALLOCATE PREPARE alterStatement;

-- 添加 description 字段
SET @columnname = 'description';
SET @preparedStatement = (SELECT IF(
  (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
   WHERE (table_name = @tablename)
   AND (table_schema = @dbname)
   AND (column_name = @columnname)) > 0,
  'SELECT ''description already exists'' AS message;',
  'ALTER TABLE `hrm_dept` ADD COLUMN `description` VARCHAR(500) COMMENT ''描述'' AFTER `dept_order`;'
));
PREPARE alterStatement FROM @preparedStatement;
EXECUTE alterStatement;
DEALLOCATE PREPARE alterStatement;

-- 添加索引（如果不存在）
SET @indexname = 'idx_dept_code';
SET @preparedStatement = (SELECT IF(
  (SELECT COUNT(*) FROM INFORMATION_SCHEMA.STATISTICS
   WHERE table_schema = @dbname
   AND table_name = @tablename
   AND index_name = @indexname) > 0,
  'SELECT ''Index idx_dept_code already exists'' AS message;',
  'ALTER TABLE `hrm_dept` ADD INDEX `idx_dept_code` (`dept_code`);'
));
PREPARE alterStatement FROM @preparedStatement;
EXECUTE alterStatement;
DEALLOCATE PREPARE alterStatement;

-- 修改 post_type 字段为可选
ALTER TABLE `hrm_dept` MODIFY COLUMN `post_type` VARCHAR(20) COMMENT '岗位类型';

SELECT '数据库字段更新完成！' AS message;

