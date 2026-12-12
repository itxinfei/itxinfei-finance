package com.itxinfei.finance.consumer.depository;

import com.alibaba.fastjson2.JSON;
import com.itxinfei.finance.api.consumer.model.BalanceDetailsDTO;
import lombok.extern.slf4j.Slf4j;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * 存管余额查询客户端：封装对存管系统 {@code /balance-details/{userNo}} 的 HTTP 调用。
 *
 * <p>单独成组件而非散落在某个 Service 内，是为了让账户域（我的余额）与银行卡域（解绑前冻结校验）
 * 复用同一通道，且不引入服务间循环依赖。
 */
@Slf4j
@Component
public class BalanceQueryClient {

    @Value("${depository.url}")
    private String depositoryURL;

    private final OkHttpClient okHttpClient = new OkHttpClient().newBuilder().build();

    /**
     * 查询用户余额（含冻结金额）。
     * @param userNo 用户在存管系统的编码
     * @return 余额信息；调用失败或响应异常返回 null
     */
    public BalanceDetailsDTO getBalance(String userNo) {
        String url = depositoryURL + "/balance-details/" + userNo;
        Request request = new Request.Builder().url(url).build();
        try (Response response = okHttpClient.newCall(request).execute()) {
            if (!response.isSuccessful() || response.body() == null) {
                log.warn("调用存管系统获取余额失败：url={}, code={}", url, response.code());
                return null;
            }
            return JSON.parseObject(response.body().string(), BalanceDetailsDTO.class);
        } catch (Exception e) {
            log.warn("调用存管系统{}获取余额失败", url, e);
            return null;
        }
    }
}
