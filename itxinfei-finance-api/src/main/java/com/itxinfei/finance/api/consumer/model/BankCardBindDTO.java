package com.itxinfei.finance.api.consumer.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 绑卡请求（FR-104）。
 *
 * <p>真实四要素核验需银行通道，平台侧先做本地规则校验（卡号 Luhn、预留手机号与账户绑定手机一致），
 * 银行通道接入后由 {@code POST /my/bank-cards/q} 返回最终结论。
 */
@Data
@Schema(name = "BankCardBindDTO", description = "绑卡请求")
public class BankCardBindDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "银行编码", example = "ICBC")
    private String bankCode;

    @Schema(description = "银行名称", example = "中国工商银行")
    private String bankName;

    @Schema(description = "银行卡号（仅数字）", example = "6222020200000000")
    private String cardNumber;

    @Schema(description = "银行预留手机号", example = "13800138000")
    private String mobile;
}
