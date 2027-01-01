package com.itxinfei.finance.depository.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 存管异步通知留痕表（I-12）
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("depository_notify_log")
public class DepositoryNotifyLog implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId("ID")
    private Long id;

    /**
     * 请求流水号
     */
    @TableField("REQUEST_NO")
    private String requestNo;

    /**
     * 存管接口名
     */
    @TableField("SERVICE_NAME")
    private String serviceName;

    /**
     * 平台编号
     */
    @TableField("PLATFORM_NO")
    private String platformNo;

    /**
     * 指令方向 IN/OUT
     */
    @TableField("DIRECTION")
    private String direction;

    /**
     * 回调原始报文
     */
    @TableField("REQ_PAYLOAD")
    private String reqPayload;

    /**
     * 回调到达时间
     */
    @TableField("NOTIFY_DATE")
    private LocalDateTime notifyDate;

    /**
     * 删除标识
     */
    @TableField("IS_DELETED")
    private Boolean deleted;
}
