package com.itxinfei.finance.account.client;

import com.alibaba.fastjson.JSONObject;
import com.itxinfei.finance.account.common.FundConstants;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;
import okhttp3.FormBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.concurrent.TimeUnit;

/**
 * 银行存管指令客户端（FR-107/108）。
 *
 * <p>存管接口是「银行网关」风格：提交后 302 重定向到 callbackUrl，并在 Location 上带
 * {@code code}（0=成功 1=失败 2=异常）与 {@code msg}。因此这里禁用自动跟随重定向，从 Location 解析结果。
 *
 * <p>失败不抛异常，统一返回 {@link Result}，由业务层落库并决定提示口径。
 */
@Slf4j
@Component
public class DepositoryClient {

    /** 存管处理成功。 */
    private static final String CODE_SUCCESS = "0";
    /** 存管处理失败（银行拒绝等）。 */
    private static final String CODE_FAIL = "1";

    @Value("${depository.url:http://localhost:53060}")
    private String depositoryURL;
    @Value("${depository.app-code:itxinfei-finance}")
    private String appCode;
    @Value("${depository.callback-url:http://localhost/fund/callback?}")
    private String callbackUrl;

    private final OkHttpClient okHttpClient = new OkHttpClient().newBuilder()
            .connectTimeout(5, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            // 必须关闭自动跟随，否则会被带到 callbackUrl 拿不到结果码
            .followRedirects(false)
            .build();

    /**
     * 充值指令（FR-107）。
     *
     * @param requestNo 请求流水号（幂等键）
     */
    public Result recharge(String userNo, BigDecimal amount, String bankCode, String bankName,
                           String cardNumber, String mobile, String password, String requestNo) {
        FormBody body = new FormBody.Builder()
                .add("requestNo", requestNo)
                .add("appCode", appCode)
                .add("userNo", userNo)
                .add("amount", amount.toPlainString())
                .add("bankCode", bankCode)
                .add("bankName", bankName)
                .add("cardNumber", cardNumber)
                .add("mobile", mobile)
                .add("password", password)
                .add("callbackUrl", callbackUrl)
                .build();
        return post("/trans/recharge-details", body);
    }

    /**
     * 提现指令（FR-108）。存管侧不校验支付密码，验证由账户域完成。
     *
     * @param requestNo  请求流水号（幂等键）
     * @param commission 平台佣金（BR-W04 待定，默认 0）
     */
    public Result withdraw(String userNo, BigDecimal amount, BigDecimal commission, String bankCode,
                           String bankName, String cardNumber, String mobile, String requestNo) {
        FormBody body = new FormBody.Builder()
                .add("requestNo", requestNo)
                .add("appCode", appCode)
                .add("userNo", userNo)
                .add("amount", amount.toPlainString())
                .add("commission", commission.toPlainString())
                .add("bankCode", bankCode)
                .add("bankName", bankName)
                .add("cardNumber", cardNumber)
                .add("mobile", mobile)
                .add("callbackUrl", callbackUrl)
                .build();
        return post("/trans/withdraw-details", body);
    }

    private Result post(String path, FormBody body) {
        String url = depositoryURL + path;
        Request request = new Request.Builder().url(url).post(body).build();
        try (Response response = okHttpClient.newCall(request).execute()) {
            String location = response.header("Location");
            if (location != null && !location.isBlank()) {
                return parseCallback(location);
            }
            log.warn("调用存管 {} 未返回重定向：code={}", path, response.code());
            return Result.fail("存管未返回处理结果");
        } catch (Exception e) {
            log.warn("调用存管{}{} 失败", depositoryURL, path, e);
            return Result.fail("存管通道不可用");
        }
    }

    /**
     * 解析形如 {@code http://...?code=0&msg=xxx} 的回调地址。
     */
    private Result parseCallback(String location) {
        int idx = location.indexOf('?');
        if (idx < 0) {
            return Result.fail("存管回调缺少结果码");
        }
        JSONObject params = new JSONObject();
        for (String pair : location.substring(idx + 1).split("&")) {
            int eq = pair.indexOf('=');
            if (eq > 0) {
                params.put(pair.substring(0, eq), pair.substring(eq + 1));
            }
        }
        String code = params.getString("code");
        String msg = params.getString("msg");
        if (CODE_SUCCESS.equals(code)) {
            return Result.success();
        }
        if (CODE_FAIL.equals(code)) {
            return Result.fail(msg == null ? "存管处理失败" : msg);
        }
        return Result.fail(msg == null ? "存管处理异常" : msg);
    }

    /**
     * 按请求流水号查询存管处理结果（补偿对账，FR-107/108）。
     * @param bizType   RECHARGE / WITHDRAW
     * @param requestNo 请求流水号
     * @return 存管记录；不存在或调用失败返回 null
     */
    public RecordResult queryRecord(String bizType, String requestNo) {
        String path = FundConstants.BIZ_TYPE_RECHARGE.equals(bizType)
                ? "/l/fund-records/recharge/" + requestNo
                : "/l/fund-records/withdraw/" + requestNo;
        String url = depositoryURL + path;
        Request request = new Request.Builder().url(url).get().build();
        try (Response response = okHttpClient.newCall(request).execute()) {
            if (!response.isSuccessful() || response.body() == null) {
                log.warn("查询存管记录失败：url={}, code={}", url, response.code());
                return null;
            }
            JSONObject body = JSONObject.parseObject(response.body().string(), JSONObject.class);
            if (body == null || body.getIntValue("code") != 0) {
                return null;
            }
            JSONObject data = body.getJSONObject("result");
            if (data == null || !StringUtils.hasText(data.getString("requestNo"))) {
                return null;
            }
            RecordResult result = new RecordResult();
            result.setRequestNo(data.getString("requestNo"));
            result.setUserNo(data.getString("userNo"));
            result.setAmount(data.getBigDecimal("amount"));
            // 存管状态：1=成功 2=失败 0=待处理（见 StatusCode）
            result.setStatus(data.getInteger("status"));
            return result;
        } catch (Exception e) {
            log.warn("查询存管记录{}失败", url, e);
            return null;
        }
    }

    /**
     * 查询存管可用余额（提现前校验、流水快照用）。
     *
     * @return 余额快照；调用失败返回 null
     */
    public Balance queryBalance(String userNo) {
        String url = depositoryURL + "/balance-details/" + userNo;
        Request request = new Request.Builder().url(url).get().build();
        try (Response response = okHttpClient.newCall(request).execute()) {
            if (!response.isSuccessful() || response.body() == null) {
                log.warn("查询存管余额失败：url={}, code={}", url, response.code());
                return null;
            }
            JSONObject body = JSONObject.parseObject(response.body().string(), JSONObject.class);
            if (body == null) {
                return null;
            }
            Balance balance = new Balance();
            balance.setBalance(body.getBigDecimal("balance"));
            balance.setFreezeAmount(body.getBigDecimal("freezeAmount"));
            return balance;
        } catch (Exception e) {
            log.warn("查询存管余额{}失败", url, e);
            return null;
        }
    }

    /**
     * 存管处理结果。
     */
    public static class Result {

        private final boolean success;
        private final String message;

        private Result(boolean success, String message) {
            this.success = success;
            this.message = message;
        }

        public static Result success() {
            return new Result(true, null);
        }

        public static Result fail(String message) {
            return new Result(false, message);
        }

        public boolean isSuccess() {
            return success;
        }

        public String getMessage() {
            return message;
        }
    }

    /**
     * 存管记录查询结果（补偿对账用）。
     */
    public static class RecordResult {

        private String requestNo;
        private String userNo;
        private BigDecimal amount;
        /** 存管状态：1=成功 2=失败 0=待处理。 */
        private Integer status;

        public String getRequestNo() {
            return requestNo;
        }

        public void setRequestNo(String requestNo) {
            this.requestNo = requestNo;
        }

        public String getUserNo() {
            return userNo;
        }

        public void setUserNo(String userNo) {
            this.userNo = userNo;
        }

        public BigDecimal getAmount() {
            return amount;
        }

        public void setAmount(BigDecimal amount) {
            this.amount = amount;
        }

        public Integer getStatus() {
            return status;
        }

        public void setStatus(Integer status) {
            this.status = status;
        }
    }

    /**
     * 存管余额快照。
     */
    public static class Balance {

        private BigDecimal balance;
        private BigDecimal freezeAmount;

        public BigDecimal getBalance() {
            return balance;
        }

        public void setBalance(BigDecimal balance) {
            this.balance = balance;
        }

        public BigDecimal getFreezeAmount() {
            return freezeAmount;
        }

        public void setFreezeAmount(BigDecimal freezeAmount) {
            this.freezeAmount = freezeAmount;
        }
    }
}
