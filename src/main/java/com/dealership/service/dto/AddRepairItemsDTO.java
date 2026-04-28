package com.dealership.service.dto;

import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

@Data
public class AddRepairItemsDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    @NotNull(message = "工单ID不能为空")
    private Long orderId;

    private List<RepairItemDTO> repairItems;

    private List<PartDTO> parts;

    @Data
    public static class RepairItemDTO implements Serializable {
        private static final long serialVersionUID = 1L;

        private Long itemDictId;
        private String itemName;
        private java.math.BigDecimal laborHours;
        private java.math.BigDecimal laborPrice;
        private Integer quantity;
    }

    @Data
    public static class PartDTO implements Serializable {
        private static final long serialVersionUID = 1L;

        @NotNull(message = "配件ID不能为空")
        private Long partId;

        @NotNull(message = "数量不能为空")
        private Integer quantity;
    }
}
