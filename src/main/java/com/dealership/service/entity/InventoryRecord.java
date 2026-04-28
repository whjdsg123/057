package com.dealership.service.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("inventory_record")
public class InventoryRecord implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String recordNo;
    private Long partId;
    private Long orderId;
    private Long purchaseOrderId;
    private Integer type;
    private String subType;
    private Integer quantity;
    private Integer beforeQuantity;
    private Integer afterQuantity;
    private BigDecimal unitPrice;
    private BigDecimal totalAmount;
    private Long operatorId;
    private String operatorName;
    private String remark;
    private LocalDateTime createdTime;
}
