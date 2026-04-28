package com.dealership.service.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum PaymentMethodEnum {
    WECHAT("WECHAT", "微信支付"),
    ALIPAY("ALIPAY", "支付宝"),
    CASH("CASH", "现金"),
    CARD("CARD", "刷卡");

    private final String code;
    private final String desc;

    public static PaymentMethodEnum getByCode(String code) {
        for (PaymentMethodEnum method : values()) {
            if (method.getCode().equals(code)) {
                return method;
            }
        }
        return null;
    }
}
