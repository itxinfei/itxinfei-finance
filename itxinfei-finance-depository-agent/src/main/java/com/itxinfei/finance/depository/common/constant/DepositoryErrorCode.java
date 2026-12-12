
package com.itxinfei.finance.depository.common.constant;


import com.itxinfei.finance.common.domain.ErrorCode;

/**
 * 存管代理服务异常编码 16
 */
public enum DepositoryErrorCode implements ErrorCode {
    //////////////////////////////////// 交易中心异常编码 16  //////////////////////////
    /**
     * 存管代理服务校验存管系统返回数据签名失败
     */
    E_160101(160101, "存管代理服务校验存管系统返回数据签名失败"),
    E_160102(160102, "交易记录已存在"),
    E_160103(160103, "交易正在执行"),
    // FR-134 存管指令与异步通知
    E_160104(160104, "存管服务不可用（熔断/未配置）"),
    E_160105(160105, "存管指令下发/补偿失败"),
    E_160106(160106, "存管指令参数非法"),
 ;

    private int code;
    private String desc;

    @Override
    public int getCode() {
        return code;
    }

    @Override
    public String getDesc() {
        return desc;
    }

    private DepositoryErrorCode(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }


    public static DepositoryErrorCode setErrorCode(int code) {
        for (DepositoryErrorCode errorCode : DepositoryErrorCode.values()) {
            if (errorCode.getCode() == code) {
                return errorCode;
            }
        }
        return null;
    }
}
