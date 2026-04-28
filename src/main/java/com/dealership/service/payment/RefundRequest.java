package com.dealership.service.payment;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class RefundRequest {
    
    private String transactionId;
    private String outTradeNo;
    private String outRefundNo;
    private BigDecimal totalAmount;
    private BigDecimal refundAmount;
    private String refundReason;
    private String notifyUrl;
}
