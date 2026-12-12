package com.itxinfei.finance.account.client;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.itxinfei.finance.api.consumer.model.ConsumerDTO;
import com.itxinfei.finance.common.domain.CommonErrorCode;
import lombok.extern.slf4j.Slf4j;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * 用户中心实名信息查询客户端（FR-105 找回支付密码）。
 *
 * <p>调用 consumer 域内部端点 {@code /l/currConsumer/{mobile}} 获取姓名/证件号，
 * 用于重置前的实名录入比对；与账户域不产生循环依赖（account → consumer 单向）。
 */
@Slf4j
@Component
public class ConsumerProfileClient {

    @Value("${consumer.url:http://localhost:53050}")
    private String consumerURL;

    private final OkHttpClient okHttpClient = new OkHttpClient().newBuilder().build();

    /**
     * 按手机号查询用户信息。
     * @param mobile 手机号
     * @return 用户信息；调用失败或不存在返回 null
     */
    public ConsumerDTO getByMobile(String mobile) {
        String url = consumerURL + "/l/currConsumer/" + mobile;
        Request request = new Request.Builder().url(url).build();
        try (Response response = okHttpClient.newCall(request).execute()) {
            if (!response.isSuccessful() || response.body() == null) {
                log.warn("调用用户中心查询实名信息失败：url={}, code={}", url, response.code());
                return null;
            }
            JSONObject body = JSON.parseObject(response.body().string());
            if (body == null || body.getIntValue("code") != CommonErrorCode.SUCCESS.getCode()) {
                log.warn("调用用户中心查询实名信息失败：url={}, code={}", url,
                        body == null ? null : body.getInteger("code"));
                return null;
            }
            return body.getObject("result", ConsumerDTO.class);
        } catch (Exception e) {
            log.warn("调用用户中心{}查询实名信息失败", url, e);
            return null;
        }
    }
}
