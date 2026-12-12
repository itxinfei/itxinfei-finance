package com.itxinfei.finance.gateway.sentinel;

import com.alibaba.csp.sentinel.datasource.WritableDataSource;
import com.alibaba.csp.sentinel.slots.block.degrade.DegradeRule;
import com.alibaba.csp.sentinel.slots.block.degrade.DegradeRuleManager;
import com.alibaba.csp.sentinel.slots.block.flow.FlowRule;
import com.alibaba.csp.sentinel.slots.block.flow.FlowRuleManager;
import com.alibaba.csp.sentinel.slots.block.flow.param.ParamFlowRule;
import com.alibaba.csp.sentinel.slots.block.flow.param.ParamFlowRuleManager;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.ctrip.framework.apollo.Config;
import com.ctrip.framework.apollo.ConfigService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 限流规则源：Apollo 命名空间 {@code sentinel-rule}（I-08 / 专题五 S2）。
 *
 * <p>规则 JSON 结构（键 {@code rules}）：</p>
 * <pre>
 * {
 *   "flow":      [{"resource":"/itxinfei-finance-consumer/**","grade":1,"count":100,"strategy":0}],
 *   "paramFlow": [{"resource":"/itxinfei-finance-transaction/**","paramIdx":0,"grade":1,"count":20}],
 *   "degrade":   [{"resource":"/itxinfei-finance-repayment/**","grade":1,"count":5,"timeWindow":10}]
 * }
 * </pre>
 *
 * <p>仅 {@code itxinfei-finance.sentinel.enabled=true} 时装配；Apollo 变更实时生效。
 * 解析失败保留上一份有效规则并打 error 日志，不用半成品规则覆盖。</p>
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "itxinfei-finance.sentinel", name = "enabled", havingValue = "true")
public class SentinelRuleApolloDataSource implements WritableDataSource<String> {

    private static final String NAMESPACE = "sentinel-rule";
    private static final String KEY_RULES = "rules";

    /** 最近一次成功解析的规则原文。 */
    private volatile String lastRules = "";

    @PostConstruct
    public void init() {
        Config config = ConfigService.getConfig(NAMESPACE);
        config.addChangeListener(event -> {
            if (event.isChanged(KEY_RULES)) {
                reload(event.getChange(KEY_RULES).getNewValue());
            }
        });
        reload(config.getProperty(KEY_RULES, ""));
    }

    /**
     * 解析并加载三类规则；任一类解析失败即整体放弃本次更新。
     */
    public synchronized void reload(String json) {
        if (json == null || json.isBlank()) {
            log.info("Sentinel 规则为空，清空全部规则");
            FlowRuleManager.loadRules(Collections.emptyList());
            ParamFlowRuleManager.loadRules(Collections.emptyList());
            DegradeRuleManager.loadRules(Collections.emptyList());
            lastRules = "";
            return;
        }
        try {
            JSONObject root = JSON.parseObject(json);
            List<FlowRule> flowRules = parseArray(root.getJSONArray("flow"), FlowRule.class);
            List<ParamFlowRule> paramRules = parseArray(root.getJSONArray("paramFlow"), ParamFlowRule.class);
            List<DegradeRule> degradeRules = parseArray(root.getJSONArray("degrade"), DegradeRule.class);

            FlowRuleManager.loadRules(flowRules);
            ParamFlowRuleManager.loadRules(paramRules);
            DegradeRuleManager.loadRules(degradeRules);
            lastRules = json;
            log.info("Sentinel 规则已更新：flow={}, paramFlow={}, degrade={}",
                    flowRules.size(), paramRules.size(), degradeRules.size());
        } catch (Exception e) {
            log.error("Sentinel 规则解析失败，保留上一份规则（{} 字节）", lastRules.length(), e);
        }
    }

    private <T> List<T> parseArray(JSONArray array, Class<T> type) {
        List<T> result = new ArrayList<>();
        if (array == null) {
            return result;
        }
        for (int i = 0; i < array.size(); i++) {
            result.add(array.getObject(i, type));
        }
        return result;
    }

    /**
     * 规则只从 Apollo 推入，网关侧不需要回写。
     */
    @Override
    public void write(String value) {
        throw new UnsupportedOperationException("限流规则只允许由 Apollo 下发");
    }

    /**
     * Apollo 客户端随应用生命周期管理，此处无需释放资源。
     */
    @Override
    public void close() {
        // no-op
    }
}
