-- 账户账变流水（FR-106 / I-09）
-- 用途：每一笔资金变动留痕，支持资产总览与流水分页查询。
-- 注意：余额口径归属存管域（平台不接触资金），本表只记录变动事实；BALANCE_AFTER 由写入方按变动后快照写入。

USE `p2p_account`;

CREATE TABLE `account_flow` (
  `ID` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `ACCOUNT_ID` bigint(20) NOT NULL COMMENT '账户标识',
  `BIZ_TYPE` varchar(32) DEFAULT NULL COMMENT '业务类型 RECHARGE/WITHDRAW/TENDER/FREEZE/REPAY/INCOME 等',
  `AMOUNT` decimal(15,2) DEFAULT NULL COMMENT '变动金额',
  `DIRECTION` tinyint(1) DEFAULT NULL COMMENT '方向 1=收入 -1=支出',
  `BALANCE_AFTER` decimal(15,2) DEFAULT NULL COMMENT '变动后余额快照',
  `BIZ_NO` varchar(64) DEFAULT NULL COMMENT '业务流水号（幂等键）',
  `REMARK` varchar(255) DEFAULT NULL COMMENT '备注',
  `CREATE_DATE` datetime DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`ID`),
  UNIQUE KEY `uk_biz_no` (`BIZ_NO`),
  KEY `idx_account_create` (`ACCOUNT_ID`,`CREATE_DATE`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='账户账变流水表';

-- 若 p2p_account 库名不同，请先确认实际库名再执行。
