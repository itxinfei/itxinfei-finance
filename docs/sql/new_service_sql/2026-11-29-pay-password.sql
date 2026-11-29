-- 支付密码（FR-105）数据库脚本（p2p_account 库）
-- 在既有 account 表上新增三列：BCrypt 散列的支付密码、连续校验错误次数、锁定截止时间。
-- 幂等：逐列查 information_schema，已存在则跳过；重复执行不报错、不改已有数据。
-- 注意：权威结构见 docs/sql/p2p_sql/xfjr-init.sql；若 p2p_account 库名不同请先确认。

USE `p2p_account`;

SET @schema_name = 'p2p_account';
SET @table_name  = 'account';

SET @cnt = (SELECT COUNT(*) FROM information_schema.COLUMNS
            WHERE TABLE_SCHEMA = @schema_name AND TABLE_NAME = @table_name
              AND COLUMN_NAME = 'PAY_PASSWORD');
SET @ddl = IF(@cnt = 0,
  'ALTER TABLE `account` ADD COLUMN `PAY_PASSWORD` varchar(100) DEFAULT NULL COMMENT ''BCrypt 散列的支付密码，NULL 表示未设置''',
  'DO 0');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @cnt = (SELECT COUNT(*) FROM information_schema.COLUMNS
            WHERE TABLE_SCHEMA = @schema_name AND TABLE_NAME = @table_name
              AND COLUMN_NAME = 'PAY_PWD_ERROR_COUNT');
SET @ddl = IF(@cnt = 0,
  'ALTER TABLE `account` ADD COLUMN `PAY_PWD_ERROR_COUNT` int(11) NOT NULL DEFAULT 0 COMMENT ''连续校验错误次数''',
  'DO 0');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @cnt = (SELECT COUNT(*) FROM information_schema.COLUMNS
            WHERE TABLE_SCHEMA = @schema_name AND TABLE_NAME = @table_name
              AND COLUMN_NAME = 'PAY_PWD_LOCK_TIME');
SET @ddl = IF(@cnt = 0,
  'ALTER TABLE `account` ADD COLUMN `PAY_PWD_LOCK_TIME` datetime DEFAULT NULL COMMENT ''锁定截止时间，NULL 表示未锁定''',
  'DO 0');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;
