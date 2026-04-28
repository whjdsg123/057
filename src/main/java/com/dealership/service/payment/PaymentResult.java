package com.dealership.service.payment;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

@Data
@Builder
public class PaymentResult {
    
    private boolean success;
    private String code;
    private String message;
    
    private String transactionId;
    private String outTradeNo;
    private String paymentType;
    
    private String prepayId;
    private String codeUrl;
    private String qrCode;
    private String mwebUrl;
    private String appId;
    private String timeStamp;
    private String nonceStr;
    private String packageStr;
    private String signType;
    private String paySign;
    
    private BigDecimal amount;
    private String currency;
    private LocalDateTime payTime;
    private String payer;
    private String status;
    
    private Map<String, Object> rawResponse;
}
