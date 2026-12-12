package com.itxinfei.finance.consumer.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.itxinfei.finance.api.consumer.model.BankCardBindDTO;
import com.itxinfei.finance.api.consumer.model.BankCardDTO;
import com.itxinfei.finance.api.consumer.model.CardVerifyResultDTO;
import com.itxinfei.finance.common.domain.BusinessException;
import com.itxinfei.finance.common.domain.StatusCode;
import com.itxinfei.finance.consumer.depository.BalanceQueryClient;
import com.itxinfei.finance.consumer.entity.BankCard;
import com.itxinfei.finance.consumer.entity.Consumer;
import com.itxinfei.finance.consumer.mapper.BankCardMapper;
import com.itxinfei.finance.consumer.mapper.ConsumerMapper;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * FR-104 绑卡规则：卡号校验、预留手机号一致、上限 3 张、冻结资金不可解绑。
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("银行卡：绑定与解绑规则")
class BankCardServiceTest {

    /** Luhn 合法的 Visa 测试卡号 */
    private static final String VALID_CARD = "4111111111111111";
    private static final String MOBILE = "13800138000";

    @Mock
    private BankCardMapper bankCardMapper;

    @Mock
    private ConsumerMapper consumerMapper;

    @Mock
    private BalanceQueryClient balanceQueryClient;

    private BankCardService bankCardService;

    @BeforeAll
    static void initTableInfo() {
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""), BankCard.class);
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""), Consumer.class);
    }

    @BeforeEach
    void setUp() {
        bankCardService = new BankCardServiceImpl();
        ReflectionTestUtils.setField(bankCardService, "baseMapper", bankCardMapper);
        ReflectionTestUtils.setField(bankCardService, "consumerMapper", consumerMapper);
        ReflectionTestUtils.setField(bankCardService, "balanceQueryClient", balanceQueryClient);
        Jwt jwt = Jwt.withTokenValue("token").header("alg", "RS256")
                .subject(MOBILE).claim("mobile", MOBILE).build();
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(jwt, null, Collections.emptyList()));
    }

    @AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
    }

    private Consumer currentConsumer() {
        Consumer consumer = new Consumer();
        consumer.setId(1L);
        consumer.setMobile(MOBILE);
        consumer.setFullname("张三");
        consumer.setUserNo("U001");
        consumer.setIsBindCard(StatusCode.STATUS_OUT.getCode());
        return consumer;
    }

    private BankCard card(Long id, Long consumerId, String cardNumber) {
        BankCard entity = new BankCard();
        entity.setId(id);
        entity.setConsumerId(consumerId);
        entity.setCardNumber(cardNumber);
        entity.setMobile(MOBILE);
        entity.setStatus(StatusCode.STATUS_IN.getCode());
        return entity;
    }

    private BankCardBindDTO bindRequest(String cardNumber, String mobile) {
        BankCardBindDTO dto = new BankCardBindDTO();
        dto.setBankCode("ICBC");
        dto.setBankName("中国工商银行");
        dto.setCardNumber(cardNumber);
        dto.setMobile(mobile);
        return dto;
    }

    private void givenCurrentUser(Consumer consumer) {
        when(consumerMapper.selectOne(any())).thenReturn(consumer);
    }

    @Test
    @DisplayName("绑定成功：写入卡片并置 IS_BIND_CARD，卡号对外脱敏")
    void shouldBindAndMarkUser() {
        givenCurrentUser(currentConsumer());
        when(bankCardMapper.selectList(any())).thenReturn(Collections.emptyList());
        when(bankCardMapper.insert(any(com.itxinfei.finance.consumer.entity.BankCard.class))).thenReturn(1);

        BankCardDTO result = bankCardService.bind(bindRequest(VALID_CARD, MOBILE));

        assertNotNull(result);
        assertTrue(result.getCardNumber().endsWith("1111"));
        assertTrue(!result.getCardNumber().contains(VALID_CARD));
        assertEquals(StatusCode.STATUS_IN.getCode(), result.getStatus());
        verify(consumerMapper, times(1)).updateById(any(com.itxinfei.finance.consumer.entity.Consumer.class));
    }

    @Test
    @DisplayName("卡号未通过 Luhn 校验：拒绝")
    void shouldRejectInvalidCardNumber() {
        // 卡号校验先于账户查询，不应发起任何 DB 交互
        assertThrows(BusinessException.class,
                () -> bankCardService.bind(bindRequest("4111111111111112", MOBILE)));
        verify(consumerMapper, never()).selectOne(any());
        verify(bankCardMapper, never()).insert(any(com.itxinfei.finance.consumer.entity.BankCard.class));
    }

    @Test
    @DisplayName("预留手机号与账户不一致：拒绝")
    void shouldRejectMismatchedMobile() {
        givenCurrentUser(currentConsumer());

        assertThrows(BusinessException.class,
                () -> bankCardService.bind(bindRequest(VALID_CARD, "13900139000")));
        verify(bankCardMapper, never()).insert(any(com.itxinfei.finance.consumer.entity.BankCard.class));
    }

    @Test
    @DisplayName("已有 3 张可用卡：达到上限拒绝")
    void shouldRejectWhenLimitReached() {
        givenCurrentUser(currentConsumer());
        List<BankCard> bound = new ArrayList<>();
        bound.add(card(1L, 1L, "4111111111111111"));
        bound.add(card(2L, 1L, "4222222222222220"));
        bound.add(card(3L, 1L, "4333333333333334"));
        when(bankCardMapper.selectList(any())).thenReturn(bound);

        assertThrows(BusinessException.class,
                () -> bankCardService.bind(bindRequest("4444333322221111", MOBILE)));
        verify(bankCardMapper, never()).insert(any(com.itxinfei.finance.consumer.entity.BankCard.class));
    }

    @Test
    @DisplayName("重复绑同一张卡：拒绝")
    void shouldRejectDuplicateCard() {
        givenCurrentUser(currentConsumer());
        when(bankCardMapper.selectList(any()))
                .thenReturn(Collections.singletonList(card(1L, 1L, VALID_CARD)));

        assertThrows(BusinessException.class,
                () -> bankCardService.bind(bindRequest(VALID_CARD, MOBILE)));
    }

    @Test
    @DisplayName("本地校验结论：一致信息通过，手机号不一致拒绝")
    void shouldReturnVerifyConclusion() {
        givenCurrentUser(currentConsumer());

        CardVerifyResultDTO pass = bankCardService.verify(bindRequest(VALID_CARD, MOBILE));
        assertTrue(pass.getVerified());
        assertEquals("LOCAL", pass.getChannel());

        CardVerifyResultDTO reject = bankCardService.verify(bindRequest(VALID_CARD, "13900139000"));
        assertTrue(!reject.getVerified());
    }

    @Test
    @DisplayName("解绑他人卡：拒绝")
    void shouldRejectUnbindOthersCard() {
        givenCurrentUser(currentConsumer());
        when(bankCardMapper.selectById(9L)).thenReturn(card(9L, 99L, VALID_CARD));

        assertThrows(BusinessException.class, () -> bankCardService.unbind(9L));
        verify(bankCardMapper, never()).deleteById(any());
    }

    @Test
    @DisplayName("存在冻结资金：拒绝解绑")
    void shouldRejectUnbindWithFrozenFunds() {
        givenCurrentUser(currentConsumer());
        when(bankCardMapper.selectById(1L)).thenReturn(card(1L, 1L, VALID_CARD));
        com.itxinfei.finance.api.consumer.model.BalanceDetailsDTO balance =
                new com.itxinfei.finance.api.consumer.model.BalanceDetailsDTO();
        balance.setFreezeAmount(new BigDecimal("100.00"));
        when(balanceQueryClient.getBalance("U001")).thenReturn(balance);

        assertThrows(BusinessException.class, () -> bankCardService.unbind(1L));
        verify(bankCardMapper, never()).deleteById(any());
    }

    @Test
    @DisplayName("余额查询失败：fail closed 拒绝解绑")
    void shouldRejectUnbindWhenBalanceQueryFails() {
        givenCurrentUser(currentConsumer());
        when(bankCardMapper.selectById(1L)).thenReturn(card(1L, 1L, VALID_CARD));
        when(balanceQueryClient.getBalance("U001")).thenReturn(null);

        assertThrows(BusinessException.class, () -> bankCardService.unbind(1L));
        verify(bankCardMapper, never()).deleteById(any());
    }

    @Test
    @DisplayName("解绑成功：最后一张卡时置 IS_BIND_CARD=0")
    void shouldUnbindLastCardAndResetFlag() {
        Consumer consumer = currentConsumer();
        consumer.setIsBindCard(StatusCode.STATUS_IN.getCode());
        givenCurrentUser(consumer);
        when(bankCardMapper.selectById(1L)).thenReturn(card(1L, 1L, VALID_CARD));
        com.itxinfei.finance.api.consumer.model.BalanceDetailsDTO balance =
                new com.itxinfei.finance.api.consumer.model.BalanceDetailsDTO();
        balance.setFreezeAmount(BigDecimal.ZERO);
        when(balanceQueryClient.getBalance("U001")).thenReturn(balance);
        // 解绑后统计剩余可用卡，走的是 selectCount
        when(bankCardMapper.selectCount(any())).thenReturn(0L);

        bankCardService.unbind(1L);

        verify(bankCardMapper, times(1)).deleteById(1L);
        verify(consumerMapper, times(1)).updateById(any(com.itxinfei.finance.consumer.entity.Consumer.class));
    }
}
