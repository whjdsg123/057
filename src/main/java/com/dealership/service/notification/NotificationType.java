package com.dealership.service.notification;

import lombok.Getter;

@Getter
public enum NotificationType {
    
    WORK_ORDER_STATUS("工单状态变更", true, true, true),
    WORK_ORDER_COMPLETED("工单完成", true, true, true),
    INVENTORY_ALERT("库存预警", false, true, true),
    PURCHASE_REQUEST("采购申请", false, true, true),
    PAYMENT_SUCCESS("支付成功", true, true, true),
    BILL_NOTICE("账单通知", true, true, false),
    SYSTEM_NOTICE("系统通知", false, false, true);
    
    private final String description;
    private final boolean sendSms;
    private final boolean sendEmail;
    private final boolean sendWebSocket;
    
    NotificationType(String description, boolean sendSms, boolean sendEmail, boolean sendWebSocket) {
        this.description = description;
        this.sendSms = sendSms;
        this.sendEmail = sendEmail;
        this.sendWebSocket = sendWebSocket;
    }
}
