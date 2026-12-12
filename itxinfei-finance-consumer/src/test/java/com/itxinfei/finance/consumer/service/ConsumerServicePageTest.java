package com.itxinfei.finance.consumer.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.itxinfei.finance.api.consumer.model.ConsumerDTO;
import com.itxinfei.finance.common.domain.PageVO;
import com.itxinfei.finance.consumer.entity.Consumer;
import com.itxinfei.finance.consumer.mapper.ConsumerMapper;
import java.math.BigDecimal;
import java.util.List;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * 管理端用户分页查询（I-11 样板）：参数边界、空结果短路、筛选条件透传。
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("用户分页查询：管理端列表接口")
class ConsumerServicePageTest {

    /** 纯 Mockito 无 MyBatis-Plus 上下文，需手动初始化实体 TableInfo 以支持 Lambda 列解析。 */
    @BeforeAll
    static void initTableInfo() {
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""), Consumer.class);
    }

    @Mock
    private ConsumerMapper consumerMapper;

    @InjectMocks
    private ConsumerServiceImpl consumerService;

    @BeforeEach
    void setUp() {
        // ServiceImpl 的 baseMapper 由容器注入，单测里手工替换为 mock
        ReflectionTestUtils.setField(consumerService, "baseMapper", consumerMapper);
    }

    private Consumer sampleConsumer() {
        Consumer consumer = new Consumer();
        consumer.setId(1L);
        consumer.setUserNo("U20261128001");
        consumer.setFullname("张三");
        consumer.setMobile("13800138000");
        consumer.setStatus(1);
        consumer.setIsBindCard(1);
        consumer.setLoanAmount(new BigDecimal("50000.00"));
        return consumer;
    }

    @Test
    @DisplayName("正常分页：返回内容/总数/页码口径正确")
    void shouldReturnPageContentAndPagingFields() {
        when(consumerMapper.selectCount(any())).thenReturn(1L);
        when(consumerMapper.selectList(any())).thenReturn(List.of(sampleConsumer()));

        PageVO<ConsumerDTO> page = consumerService.getConsumerPage(null, null, null, 2, 20);

        assertEquals(1, page.getContent().size());
        assertEquals(1L, page.getTotal());
        assertEquals(2, page.getPageNo());
        assertEquals(20, page.getPageSize());
        assertEquals("U20261128001", page.getContent().get(0).getUserNo());
        assertEquals("13800138000", page.getContent().get(0).getMobile());
    }

    @Test
    @DisplayName("页码与每页条数归一化：小于 1 回退，超过上限截断为 200")
    void shouldNormalizePagingArguments() {
        when(consumerMapper.selectCount(any())).thenReturn(0L);

        PageVO<ConsumerDTO> page = consumerService.getConsumerPage(null, null, null, 0, 500);

        assertEquals(1, page.getPageNo());
        assertEquals(200, page.getPageSize());
        assertEquals(0L, page.getTotal());
        assertTrue(page.getContent().isEmpty());
        verify(consumerMapper, never()).selectList(any());
    }

    @Test
    @DisplayName("总数为 0 时短路：不再查询列表")
    void shouldSkipListQueryWhenTotalIsZero() {
        when(consumerMapper.selectCount(any())).thenReturn(0L);

        PageVO<ConsumerDTO> page = consumerService.getConsumerPage(null, null, null, 1, 10);

        assertTrue(page.getContent().isEmpty());
        verify(consumerMapper, times(1)).selectCount(any());
        verify(consumerMapper, never()).selectList(any());
    }

    @Test
    @DisplayName("筛选条件透传：手机号模糊、编号精确、状态精确进入 SQL 条件")
    void shouldPassFilterConditionsToSql() {
        when(consumerMapper.selectCount(any())).thenReturn(1L);
        when(consumerMapper.selectList(any())).thenReturn(List.of(sampleConsumer()));

        consumerService.getConsumerPage("138", "U20261128001", 1, 1, 20);

        ArgumentCaptor<QueryWrapper<Consumer>> captor = ArgumentCaptor.forClass(QueryWrapper.class);
        verify(consumerMapper).selectCount(captor.capture());
        String sqlSegment = captor.getValue().getSqlSegment().toUpperCase();

        assertTrue(sqlSegment.contains("LIKE"), "手机号应为模糊条件：" + sqlSegment);
        assertTrue(sqlSegment.contains("USER_NO"), "应带用户编号条件：" + sqlSegment);
        assertTrue(sqlSegment.contains("STATUS"), "应带状态条件：" + sqlSegment);
        assertTrue(sqlSegment.contains("DESC"), "应默认按主键倒序：" + sqlSegment);
    }

    @Test
    @DisplayName("无条件查询：仅按主键倒序，不产生 LIKE 条件")
    void shouldBuildUnfilteredCondition() {
        when(consumerMapper.selectCount(any())).thenReturn(0L);

        consumerService.getConsumerPage("", "", null, 1, 20);

        ArgumentCaptor<QueryWrapper<Consumer>> captor = ArgumentCaptor.forClass(QueryWrapper.class);
        verify(consumerMapper).selectCount(captor.capture());
        String sqlSegment = captor.getValue().getSqlSegment().toUpperCase();

        assertFalse(sqlSegment.contains("LIKE"), "空条件不应生成 LIKE：" + sqlSegment);
        assertTrue(sqlSegment.contains("ORDER BY"), "应带默认排序：" + sqlSegment);
    }
}
