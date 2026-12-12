package com.itxinfei.finance.account.client;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.itxinfei.finance.api.consumer.model.BankCardDTO;
import lombok.extern.slf4j.Slf4j;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

/**
 * 用户中心银行卡查询客户端（FR-107/108 资金操作前校验卡的归属与状态）。
 *
 * <p>调用 consumer 内部端点 {@code /l/bank-cards/by-consumer/{consumerId}}，明文返回；
 * 调用失败返回空列表（由业务层拒绝操作，fail closed）。
 */
@Slf4j
@Component
public class BankCardQueryClient {

    @Value("${consumer.url:http://localhost:53050}")
    private String consumerURL;

    private final OkHttpClient okHttpClient = new OkHttpClient().newBuilder().build();

    /**
     * 按用户标识查询全部银行卡。
     *
     * @return 卡列表；无记录或调用失败返回空列表
     */
    public List<BankCardDTO> listByConsumerId(Long consumerId) {
        String url = consumerURL + "/l/bank-cards/by-consumer/" + consumerId;
        Request request = new Request.Builder().url(url).build();
        try (Response response = okHttpClient.newCall(request).execute()) {
            if (!response.isSuccessful() || response.body() == null) {
                log.warn("查询用户银行卡失败：url={}, code={}", url, response.code());
                return Collections.emptyList();
            }
            String body = response.body().string();
            JSONArray result = JSON.parseObject(body).getJSONArray("result");
            if (result == null) {
                return Collections.emptyList();
            }
            return result.toJavaList(BankCardDTO.class);
        } catch (Exception e) {
            log.warn("调用用户中心{}查询银行卡失败", url, e);
            return Collections.emptyList();
        }
    }
}
