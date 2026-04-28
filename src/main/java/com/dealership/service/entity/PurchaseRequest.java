package com.dealership.service.entity;

import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("purchase_request")
public class PurchaseRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String requestNo;
    private Long partId;
    private String partCode;
    private String partName;
    private Integer requestQuantity;
    private Integer currentStock;
    private Integer minStock;
    private String reason;
    private Long orderId;
    private String status;
    private Long requesterId;
    private String requesterName;
    private Long approverId;
    private String approverName;
    private String approveRemark;
    private LocalDateTime approveTime;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
    @TableLogic
    private Integer deleted;
}
