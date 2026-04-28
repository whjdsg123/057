package com.dealership.service.notification;

import lombok.Getter;

@Getter
public enum SmsTemplateEnum {

    WORK_ORDER_STATUS_CHANGE("SMS_123456789", "工单状态变更通知"),
    WORK_ORDER_COMPLETED("SMS_123456790", "工单完成通知"),
    INVENTORY_ALERT("SMS_123456791", "库存预警通知"),
    PURCHASE_REQUEST("SMS_123456792", "采购申请通知"),
    PAYMENT_SUCCESS("SMS_123456793", "支付成功通知"),
    REVIEW_THANK("SMS_123456794", "评价感谢通知");

    private final String code;
    private final String name;

    SmsTemplateEnum(String code, String name) {
        this.code = code;
        this.name = name;
    }
}
