package com.dealership.service.entity;

import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("work_order")
public class WorkOrder implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String orderNo;
    private Long customerId;
    private Long vehicleId;
    private Long receptionistId;
    private Long technicianId;
    private String status;
    private String faultDescription;
    private BigDecimal estimatedAmount;
    private BigDecimal actualAmount;
    private BigDecimal materialCost;
    private BigDecimal laborCost;
    private LocalDateTime receptionTime;
    private LocalDateTime startTime;
    private LocalDateTime pendingInspectionTime;
    private LocalDateTime completedTime;
    private LocalDateTime expectedCompletionTime;
    private String remark;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
    @TableLogic
    private Integer deleted;
}
