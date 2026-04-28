package com.dealership.service.notification;

import lombok.Getter;

@Getter
public enum EmailTemplateEnum {

    WORK_ORDER_STATUS("work-order-status", "工单状态变更通知"),
    WORK_ORDER_COMPLETED("work-order-completed", "工单完成通知"),
    INVENTORY_ALERT("inventory-alert", "库存预警通知"),
    PURCHASE_REQUEST("purchase-request", "采购申请通知"),
    PAYMENT_SUCCESS("payment-success", "支付成功通知"),
    BILL_NOTICE("bill-notice", "账单通知");

    private final String templateName;
    private final String description;

    EmailTemplateEnum(String templateName, String description) {
        this.templateName = templateName;
        this.description = description;
    }
}
