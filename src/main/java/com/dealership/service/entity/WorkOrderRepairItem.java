package com.dealership.service.entity;

import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("work_order_repair_item")
public class WorkOrderRepairItem implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long orderId;
    private Long itemDictId;
    private String itemName;
    private Integer itemType;
    private BigDecimal laborHours;
    private BigDecimal laborPrice;
    private BigDecimal laborAmount;
    private Integer quantity;
    private BigDecimal unitPrice;
    private BigDecimal totalAmount;
    private Long technicianId;
    private String technicianName;
    private String remark;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
    @TableLogic
    private Integer deleted;
}
