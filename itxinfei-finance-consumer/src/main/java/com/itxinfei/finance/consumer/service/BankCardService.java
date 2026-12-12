package com.itxinfei.finance.consumer.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.itxinfei.finance.api.consumer.model.BankCardBindDTO;
import com.itxinfei.finance.api.consumer.model.BankCardDTO;
import com.itxinfei.finance.api.consumer.model.CardVerifyResultDTO;
import com.itxinfei.finance.consumer.entity.BankCard;

/**
 * 银行卡服务（FR-104）：绑卡、解绑、校验、查询。
 *
 * <p>规则：仅限本人卡（预留手机号与账户绑定手机一致）；最多绑 3 张；存在冻结资金不可解绑。
 */
public interface BankCardService extends IService<BankCard> {

    /**
     * 按卡号查询（全局，供开户判重等内部业务使用）。
     * @param cardNumber 卡号
     * @return 卡信息；不存在返回 null
     */
    BankCardDTO getByCardNumber(String cardNumber);

    /**
     * 按用户 ID 查询其银行卡（内部使用）。
     * @param consumerId 用户 ID
     * @return 卡信息；不存在返回 null
     */
    BankCardDTO getByConsumerId(Long consumerId);

    /**
     * 按用户 ID 查询其全部银行卡（内部使用，FR-107/108 资金校验）。
     * @param consumerId 用户 ID
     * @return 卡列表（明文），无记录返回空列表
     */
    java.util.List<com.itxinfei.finance.api.consumer.model.BankCardDTO> listByConsumerId(Long consumerId);

    /**
     * 按卡号查询本人的银行卡（FR-104）。
     *
     * <p>仅返回当前登录用户名下的卡，避免通过卡号探测他人卡片是否存在。
     * @param cardNumber 卡号
     * @return 卡信息（已脱敏）；非本人卡或不存在均返回 null
     */
    BankCardDTO getMyCardByNumber(String cardNumber);

    /**
     * 本地规则校验（FR-104 AC2）。
     *
     * <p>校验项：卡号格式（Luhn）、银行预留手机号与账户绑定手机一致、账户已实名（姓名非空）。
     * 真实银行四要素通道未接入前，结论仅供前端参考，不代表银行核验结果。
     * @param bindDTO 待校验的卡片信息
     * @return 校验结论（含渠道 LOCAL）
     */
    CardVerifyResultDTO verify(BankCardBindDTO bindDTO);

    /**
     * 绑卡：校验通过后写入 bank_card 并更新用户 IS_BIND_CARD。
     * @param bindDTO 卡片信息
     * @return 新绑定的卡信息
     */
    BankCardDTO bind(BankCardBindDTO bindDTO);

    /**
     * 解绑：校验归属与冻结资金后移除卡片。
     * @param id 银行卡主键
     */
    void unbind(Long id);
}
