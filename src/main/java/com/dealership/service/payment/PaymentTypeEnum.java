package com.dealership.service.payment;

import lombok.Getter;

@Getter
public enum PaymentTypeEnum {
    
    WECHAT("WECHAT", "微信支付"),
    ALIPAY("ALIPAY", "支付宝"),
    CASH("CASH", "现金"),
    CARD("CARD", "刷卡"),
    MOCK("MOCK", "模拟支付");
    
    private final String code;
    private final String name;
    
    PaymentTypeEnum(String code, String name) {
        this.code = code;
        this.name = name;
    }
    
    public static PaymentTypeEnum getByCode(String code) {
        for (PaymentTypeEnum type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        return null;
    }
}
