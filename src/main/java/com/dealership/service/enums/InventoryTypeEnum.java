package com.dealership.service.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum InventoryTypeEnum {
    IN(1, "入库"),
    OUT(2, "出库"),
    CHECK(3, "盘点");

    private final Integer code;
    private final String desc;

    public static InventoryTypeEnum getByCode(Integer code) {
        for (InventoryTypeEnum type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        return null;
    }
}
