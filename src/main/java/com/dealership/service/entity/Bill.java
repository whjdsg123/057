package com.dealership.service.entity;

import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("bill")
public class Bill implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String billNo;
    private Long orderId;
    private Long customerId;
    private BigDecimal materialCost;
    private BigDecimal laborCost;
    private BigDecimal discountAmount;
    private BigDecimal totalAmount;
    private BigDecimal paidAmount;
    private String status;
    private String paymentMethod;
    private LocalDateTime paidTime;
    private String remark;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
    @TableLogic
    private Integer deleted;
}
