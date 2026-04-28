package com.dealership.service.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

@Data
public class CreateWorkOrderDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    @NotNull(message = "客户ID不能为空")
    private Long customerId;

    @NotNull(message = "车辆ID不能为空")
    private Long vehicleId;

    @NotBlank(message = "故障描述不能为空")
    private String faultDescription;

    private String remark;

    private List<RepairItemDTO> estimatedItems;

    @Data
    public static class RepairItemDTO implements Serializable {
        private static final long serialVersionUID = 1L;

        private Long itemDictId;
        private String itemName;
        private java.math.BigDecimal laborHours;
        private java.math.BigDecimal laborPrice;
        private java.math.BigDecimal unitPrice;
        private Integer quantity;
    }
}
