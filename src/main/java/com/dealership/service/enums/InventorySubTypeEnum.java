package com.dealership.service.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum InventorySubTypeEnum {
    PURCHASE("PURCHASE", "采购入库"),
    RETURN("RETURN", "退货入库"),
    USE("USE", "使用出库"),
    SALE("SALE", "销售出库"),
    CHECK("CHECK", "盘点调整");

    private final String code;
    private final String desc;

    public static InventorySubTypeEnum getByCode(String code) {
        for (InventorySubTypeEnum type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        return null;
    }
}
