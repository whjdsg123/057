package com.dealership.service.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("payment_record")
public class PaymentRecord implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String paymentNo;
    private Long billId;
    private Long orderId;
    private Long customerId;
    private String paymentMethod;
    private BigDecimal amount;
    private String transactionId;
    private String status;
    private String remark;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
}
