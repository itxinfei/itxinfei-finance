-- 充值/提现记录（FR-107/108）数据库脚本（p2p_account 库）
-- 沿用历史列结构，新增 REMARK（失败原因）与 REQUEST_NO 唯一索引（幂等键）。
-- 幂等：CREATE TABLE IF NOT EXISTS；REMARK 列与唯一索引先查 information_schema 再补。
-- 注意：权威结构见 docs/sql/p2p_sql/xfjr-init.sql；若 p2p_account 库名不同请先确认。

USE `p2p_account`;

CREATE TABLE IF NOT EXISTS `recharge_record` (
  `ID` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `ACCOUNT_ID` bigint(20) DEFAULT NULL COMMENT '账户 ID（账变流水关联）',
  `CONSUMER_ID` bigint(20) DEFAULT NULL COMMENT '用户标识',
  `USER_NO` varchar(50) DEFAULT NULL COMMENT '用户编码,生成唯一,用户在存管系统标识',
  `AMOUNT` decimal(10,2) DEFAULT NULL COMMENT '金额',
  `CREATE_DATE` datetime DEFAULT NULL COMMENT '触发时间',
  `REQUEST_NO` varchar(64) DEFAULT NULL COMMENT '请求流水号',
  `CALLBACK_STATUS` tinyint(1) DEFAULT '0' COMMENT '处理状态 0=待处理 1=成功 2=失败',
  `REMARK` varchar(255) DEFAULT NULL COMMENT '失败原因',
  PRIMARY KEY (`ID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='充值记录表';

CREATE TABLE IF NOT EXISTS `withdraw_record` (
  `ID` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `ACCOUNT_ID` bigint(20) DEFAULT NULL COMMENT '账户 ID（账变流水关联）',
  `CONSUMER_ID` bigint(20) DEFAULT NULL COMMENT '用户标识',
  `USER_NO` varchar(50) DEFAULT NULL COMMENT '用户编码,生成唯一,用户在存管系统标识',
  `AMOUNT` decimal(10,2) DEFAULT NULL COMMENT '金额',
  `COMMISSION` decimal(10,2) DEFAULT '0.00' COMMENT '平台佣金(BR-W04 待定,默认 0)',
  `CREATE_DATE` datetime DEFAULT NULL COMMENT '触发时间',
  `REQUEST_NO` varchar(64) DEFAULT NULL COMMENT '请求流水号',
  `CALLBACK_STATUS` tinyint(1) DEFAULT '0' COMMENT '处理状态 0=待处理 1=成功 2=失败',
  `REMARK` varchar(255) DEFAULT NULL COMMENT '失败原因',
  PRIMARY KEY (`ID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='提现记录表';

SET @schema_name = 'p2p_account';

SET @cnt = (SELECT COUNT(*) FROM information_schema.COLUMNS
            WHERE TABLE_SCHEMA = @schema_name AND TABLE_NAME = 'recharge_record'
              AND COLUMN_NAME = 'ACCOUNT_ID');
SET @ddl = IF(@cnt = 0,
  'ALTER TABLE `recharge_record` ADD COLUMN `ACCOUNT_ID` bigint(20) DEFAULT NULL COMMENT ''账户 ID（账变流水关联）''',
  'DO 0');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @cnt = (SELECT COUNT(*) FROM information_schema.COLUMNS
            WHERE TABLE_SCHEMA = @schema_name AND TABLE_NAME = 'withdraw_record'
              AND COLUMN_NAME = 'ACCOUNT_ID');
SET @ddl = IF(@cnt = 0,
  'ALTER TABLE `withdraw_record` ADD COLUMN `ACCOUNT_ID` bigint(20) DEFAULT NULL COMMENT ''账户 ID（账变流水关联）''',
  'DO 0');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @cnt = (SELECT COUNT(*) FROM information_schema.COLUMNS
            WHERE TABLE_SCHEMA = @schema_name AND TABLE_NAME = 'recharge_record'
              AND COLUMN_NAME = 'REMARK');
SET @ddl = IF(@cnt = 0,
  'ALTER TABLE `recharge_record` ADD COLUMN `REMARK` varchar(255) DEFAULT NULL COMMENT ''失败原因''',
  'DO 0');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @cnt = (SELECT COUNT(*) FROM information_schema.COLUMNS
            WHERE TABLE_SCHEMA = @schema_name AND TABLE_NAME = 'withdraw_record'
              AND COLUMN_NAME = 'REMARK');
SET @ddl = IF(@cnt = 0,
  'ALTER TABLE `withdraw_record` ADD COLUMN `REMARK` varchar(255) DEFAULT NULL COMMENT ''失败原因''',
  'DO 0');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @cnt = (SELECT COUNT(*) FROM information_schema.STATISTICS
            WHERE TABLE_SCHEMA = @schema_name AND TABLE_NAME = 'recharge_record'
              AND INDEX_NAME = 'UK_RECHARGE_REQUEST_NO');
SET @ddl = IF(@cnt = 0,
  'ALTER TABLE `recharge_record` ADD UNIQUE INDEX `UK_RECHARGE_REQUEST_NO` (`REQUEST_NO`)',
  'DO 0');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @cnt = (SELECT COUNT(*) FROM information_schema.STATISTICS
            WHERE TABLE_SCHEMA = @schema_name AND TABLE_NAME = 'withdraw_record'
              AND INDEX_NAME = 'UK_WITHDRAW_REQUEST_NO');
SET @ddl = IF(@cnt = 0,
  'ALTER TABLE `withdraw_record` ADD UNIQUE INDEX `UK_WITHDRAW_REQUEST_NO` (`REQUEST_NO`)',
  'DO 0');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;
