package com.dealership.service.payment;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

@Data
@Builder
public class PaymentRequest {
    
    private String orderNo;
    private Long billId;
    private Long customerId;
    private BigDecimal amount;
    private String subject;
    private String body;
    private String clientIp;
    private String openId;
    private LocalDateTime expireTime;
    private Map<String, Object> extra;
}
