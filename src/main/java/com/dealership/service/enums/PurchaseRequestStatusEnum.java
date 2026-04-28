package com.dealership.service.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum PurchaseRequestStatusEnum {
    PENDING("PENDING", "待审批"),
    APPROVED("APPROVED", "已批准"),
    REJECTED("REJECTED", "已拒绝"),
    PURCHASED("PURCHASED", "已采购");

    private final String code;
    private final String desc;

    public static PurchaseRequestStatusEnum getByCode(String code) {
        for (PurchaseRequestStatusEnum status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return null;
    }
}
