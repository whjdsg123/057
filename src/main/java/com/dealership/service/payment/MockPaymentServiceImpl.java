package com.dealership.service.payment;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service("mockPaymentService")
public class MockPaymentServiceImpl implements PaymentService {

    @Value("${payment.mock.enabled:true}")
    private Boolean enabled;

    @Value("${payment.mock.delay:2000}")
    private Long delay;

    @Override
    public String getPaymentType() {
        return PaymentTypeEnum.MOCK.getCode();
    }

    @Override
    public PaymentResult createPayment(PaymentRequest request) {
        if (!enabled) {
            return PaymentResult.builder()
                    .success(false)
                    .code("DISABLED")
                    .message("模拟支付服务未启用")
                    .build();
        }

        String transactionId = generateTransactionId();
        
        log.info("【模拟支付】创建支付订单");
        log.info("  订单号: {}", request.getOrderNo());
        log.info("  账单ID: {}", request.getBillId());
        log.info("  金额: {} 元", request.getAmount());
        log.info("  交易号: {}", transactionId);

        String qrCode = "http://mock-pay.com/qr/" + transactionId;
        String codeUrl = "weixin://wxpay/bizpayurl?pr=" + transactionId.substring(0, 16);

        return PaymentResult.builder()
                .success(true)
                .code("SUCCESS")
                .message("支付订单创建成功")
                .transactionId(transactionId)
                .outTradeNo(request.getOrderNo())
                .paymentType(getPaymentType())
                .prepayId("prepay_" + transactionId.substring(0, 12))
                .codeUrl(codeUrl)
                .qrCode(qrCode)
                .mwebUrl("http://mock-pay.com/h5/pay/" + transactionId)
                .appId("mock_app_id")
                .timeStamp(String.valueOf(System.currentTimeMillis() / 1000))
                .nonceStr(UUID.randomUUID().toString().replace("-", "").substring(0, 32))
                .packageStr("prepay_id=prepay_" + transactionId.substring(0, 12))
                .signType("MD5")
                .paySign(UUID.randomUUID().toString().replace("-", "").substring(0, 32))
                .amount(request.getAmount())
                .status("CREATED")
                .build();
    }

    @Override
    public PaymentResult queryPayment(String transactionId) {
        log.info("【模拟支付】查询支付状态: {}", transactionId);
        
        return PaymentResult.builder()
                .success(true)
                .code("SUCCESS")
                .message("查询成功")
                .transactionId(transactionId)
                .paymentType(getPaymentType())
                .status("SUCCESS")
                .payTime(LocalDateTime.now())
                .payer("mock_payer")
                .build();
    }

    @Override
    public PaymentResult closePayment(String transactionId) {
        log.info("【模拟支付】关闭支付订单: {}", transactionId);
        
        return PaymentResult.builder()
                .success(true)
                .code("SUCCESS")
                .message("关闭成功")
                .transactionId(transactionId)
                .paymentType(getPaymentType())
                .status("CLOSED")
                .build();
    }

    @Override
    public PaymentResult refund(RefundRequest request) {
        String refundTransactionId = generateTransactionId();
        
        log.info("【模拟支付】退款请求");
        log.info("  原交易号: {}", request.getTransactionId());
        log.info("  退款金额: {} 元", request.getRefundAmount());
        log.info("  退款交易号: {}", refundTransactionId);
        
        return PaymentResult.builder()
                .success(true)
                .code("SUCCESS")
                .message("退款成功")
                .transactionId(refundTransactionId)
                .paymentType(getPaymentType())
                .amount(request.getRefundAmount())
                .status("REFUND")
                .build();
    }

    public PaymentResult simulatePaySuccess(PaymentRequest request) {
        String transactionId = generateTransactionId();
        
        log.info("【模拟支付】模拟支付成功");
        log.info("  订单号: {}", request.getOrderNo());
        log.info("  金额: {} 元", request.getAmount());
        log.info("  交易号: {}", transactionId);
        
        return PaymentResult.builder()
                .success(true)
                .code("SUCCESS")
                .message("支付成功")
                .transactionId(transactionId)
                .outTradeNo(request.getOrderNo())
                .paymentType(getPaymentType())
                .amount(request.getAmount())
                .payTime(LocalDateTime.now())
                .payer("mock_user")
                .status("SUCCESS")
                .build();
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }

    private String generateTransactionId() {
        return "MOCK" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS"))
                + String.format("%06d", (int) (Math.random() * 1000000));
    }
}
