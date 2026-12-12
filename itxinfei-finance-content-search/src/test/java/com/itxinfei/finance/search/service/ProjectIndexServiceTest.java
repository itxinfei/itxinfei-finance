package com.itxinfei.finance.search.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.itxinfei.finance.api.search.model.ProjectQueryParamsDTO;
import com.itxinfei.finance.api.transaction.model.ProjectDTO;
import com.itxinfei.finance.common.domain.BusinessException;
import org.elasticsearch.client.Request;
import org.elasticsearch.client.RestClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
@DisplayName("标的全文检索（FR-126）")
class ProjectIndexServiceTest {

    @Mock
    private RestClient restClient;
    @InjectMocks
    private ProjectIndexServiceImpl service;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(service, "projectIndex", "p2p_project");
    }

    @Test
    @DisplayName("AC1 ES 查询异常 → 抛出 BusinessException（不再吞成 null）")
    void query_should_throw_when_es_fails() throws Exception {
        when(restClient.performRequest(any(Request.class)))
                .thenThrow(new RuntimeException("connect timeout"));
        ProjectQueryParamsDTO dto = new ProjectQueryParamsDTO();
        dto.setKeyword("测试");

        assertThrows(BusinessException.class, () -> service.queryProjectIndex(dto, 1, 10, "amount", "desc"));
    }

    @Test
    @DisplayName("AC 索引写入 id 为空 → 抛 BusinessException")
    void index_should_throw_when_id_null() {
        ProjectDTO p = new ProjectDTO();
        assertThrows(BusinessException.class, () -> service.indexProject(p));
    }

    @Test
    @DisplayName("AC 删除 id 为空 → 抛 BusinessException")
    void remove_should_throw_when_id_null() {
        assertThrows(BusinessException.class, () -> service.removeProject(null));
    }
}
