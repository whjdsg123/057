package com.dealership.service.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("inventory_alert")
public class InventoryAlert implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long partId;
    private String partCode;
    private String partName;
    private Integer currentQuantity;
    private Integer minStock;
    private Integer alertType;
    private Integer status;
    private Long handlerId;
    private String handlerName;
    private LocalDateTime handleTime;
    private String handleRemark;
    private LocalDateTime createdTime;
}
