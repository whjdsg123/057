package com.dealership.service.entity;

import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("inventory")
public class Inventory implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long partId;
    private Long warehouseId;
    private Integer quantity;
    private Integer lockedQuantity;
    private Integer availableQuantity;
    private LocalDateTime lastInTime;
    private LocalDateTime lastOutTime;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
    @TableLogic
    private Integer deleted;
}
