-- 存管异步通知留痕（I-12）
-- 用途：银行存管系统异步回调平台时，记录原始报文、来源与时间，供对账追溯（原实现只改状态、不留痕）。
-- 幂等：表已存在时重复执行会报错，可安全忽略。

USE `p2p_depository_agent`;

CREATE TABLE `depository_notify_log` (
  `ID` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `REQUEST_NO` varchar(50) DEFAULT NULL COMMENT '请求流水号',
  `SERVICE_NAME` varchar(64) DEFAULT NULL COMMENT '存管接口名',
  `PLATFORM_NO` varchar(64) DEFAULT NULL COMMENT '平台编号',
  `DIRECTION` varchar(8) NOT NULL DEFAULT 'IN' COMMENT '指令方向 IN=存管回调平台 OUT=平台发存管',
  `REQ_PAYLOAD` text COMMENT '回调原始报文（base64 解码前）',
  `NOTIFY_DATE` datetime DEFAULT NULL COMMENT '回调到达时间',
  `IS_DELETED` bit(1) NOT NULL DEFAULT b'0' COMMENT '删除标识',
  PRIMARY KEY (`ID`),
  KEY `idx_request_no` (`REQUEST_NO`),
  KEY `idx_notify_date` (`NOTIFY_DATE`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='存管异步通知留痕表';

-- 若表已由其他脚本创建，改为执行：ALTER TABLE `depository_notify_log` ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='存管异步通知留痕表';
