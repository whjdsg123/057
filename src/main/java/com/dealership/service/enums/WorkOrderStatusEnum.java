package com.dealership.service.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum WorkOrderStatusEnum {
    PENDING("PENDING", "已接车"),
    IN_PROGRESS("IN_PROGRESS", "维修中"),
    PENDING_INSPECTION("PENDING_INSPECTION", "待质检"),
    COMPLETED("COMPLETED", "已完成"),
    CANCELLED("CANCELLED", "已取消");

    private final String code;
    private final String desc;

    public static WorkOrderStatusEnum getByCode(String code) {
        for (WorkOrderStatusEnum status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return null;
    }
}
