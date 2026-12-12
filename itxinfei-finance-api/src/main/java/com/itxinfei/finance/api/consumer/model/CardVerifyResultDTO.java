package com.itxinfei.finance.api.consumer.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 银行卡校验结论（FR-104 AC2）。
 *
 * <p>当前为平台本地规则版：卡号 Luhn 校验 + 预留手机号与账户绑定手机一致。
 * 真实银行四要素通道接入后，本结构不变，由服务端切换校验实现。
 */
@Data
@Schema(name = "CardVerifyResultDTO", description = "银行卡校验结论")
public class CardVerifyResultDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "是否通过校验")
    private Boolean verified;

    @Schema(description = "校验渠道：LOCAL 本地规则 / BANK 银行四要素")
    private String channel;

    @Schema(description = "结论说明")
    private String message;

    public static CardVerifyResultDTO pass(String channel, String message) {
        CardVerifyResultDTO dto = new CardVerifyResultDTO();
        dto.setVerified(Boolean.TRUE);
        dto.setChannel(channel);
        dto.setMessage(message);
        return dto;
    }

    public static CardVerifyResultDTO reject(String channel, String message) {
        CardVerifyResultDTO dto = new CardVerifyResultDTO();
        dto.setVerified(Boolean.FALSE);
        dto.setChannel(channel);
        dto.setMessage(message);
        return dto;
    }
}
