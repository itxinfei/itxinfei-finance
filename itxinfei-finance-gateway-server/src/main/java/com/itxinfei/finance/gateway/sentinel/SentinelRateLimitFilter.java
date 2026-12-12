package com.itxinfei.finance.gateway.sentinel;

import com.alibaba.csp.sentinel.Entry;
import com.alibaba.csp.sentinel.EntryType;
import com.alibaba.csp.sentinel.SphU;
import com.alibaba.csp.sentinel.context.ContextUtil;
import com.alibaba.csp.sentinel.slots.block.BlockException;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;

/**
 * 网关限流（I-08 / 专题五 S3、S4）。
 *
 * <p>资源名取请求路径首段（如 {@code /consumer/my/account} → {@code /consumer}）；热点参数取
 * {@code X-Consumer-Id}，缺失时用客户端 IP。
 * 命中 FlowRule（QPS）、ParamFlowRule（热点参数）或 DegradeRule（熔断）时返回 429，响应体统一为
 * {@code {"code":429,"msg":"请求过于频繁，请稍后重试"}}。</p>
 *
 * <p>加法式：{@code itxinfei-finance.sentinel.enabled=true} 才装配，默认关闭，规则由
 * {@link SentinelRuleApolloDataSource} 从 Apollo 下发；未配置任何规则时不产生任何限制。</p>
 */
@Component
@ConditionalOnProperty(prefix = "itxinfei-finance.sentinel", name = "enabled", havingValue = "true")
public class SentinelRateLimitFilter implements GlobalFilter, Ordered {

    private static final String HEADER_CONSUMER_ID = "X-Consumer-Id";
    private static final String HEADER_FORWARDED_FOR = "X-Forwarded-For";

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String resource = resolveResource(exchange);
        String param = resolveHotParam(exchange);

        Entry entry = null;
        try {
            // args[0] 对应 ParamFlowRule.paramIdx=0，缺参数时传空串避免 NPE
            entry = SphU.entry(resource, EntryType.IN, 1, param == null ? "" : param);
        } catch (BlockException e) {
            return tooManyRequests(exchange);
        }

        Entry current = entry;
        return chain.filter(exchange)
                .doFinally(signal -> {
                    if (current != null) {
                        current.exit();
                    }
                    ContextUtil.exit();
                });
    }

    /**
     * 资源名取路径首段（如 {@code /consumer/my/account} → {@code /consumer}），
     * 与 Apollo 路由 id 解耦，规则可按服务域配置；单段路径直接用完整路径。
     */
    private String resolveResource(ServerWebExchange exchange) {
        String path = exchange.getRequest().getPath().value();
        if (!path.startsWith("/")) {
            return path;
        }
        int secondSlash = path.indexOf('/', 1);
        return secondSlash > 0 ? path.substring(0, secondSlash) : path;
    }

    /**
     * 热点维度：登录用户标识优先，其次来源 IP。
     */
    private String resolveHotParam(ServerWebExchange exchange) {
        HttpHeaders headers = exchange.getRequest().getHeaders();
        String consumerId = headers.getFirst(HEADER_CONSUMER_ID);
        if (consumerId != null && !consumerId.isBlank()) {
            return consumerId;
        }
        String forwarded = headers.getFirst(HEADER_FORWARDED_FOR);
        if (forwarded != null && !forwarded.isBlank()) {
            int comma = forwarded.indexOf(',');
            return comma > 0 ? forwarded.substring(0, comma).trim() : forwarded.trim();
        }
        return exchange.getRequest().getRemoteAddress() == null
                ? ""
                : exchange.getRequest().getRemoteAddress().getAddress().getHostAddress();
    }

    private Mono<Void> tooManyRequests(ServerWebExchange exchange) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.TOO_MANY_REQUESTS);
        byte[] body = "{\"code\":429,\"msg\":\"请求过于频繁，请稍后重试\"}".getBytes(StandardCharsets.UTF_8);
        DataBuffer buffer = response.bufferFactory().wrap(body);
        return response.writeWith(Mono.just(buffer));
    }

    @Override
    public int getOrder() {
        // 早于令牌黑名单（-100）：限流应最先挡住异常流量
        return -200;
    }
}
