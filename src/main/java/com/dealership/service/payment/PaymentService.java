package com.dealership.service.payment;

import java.math.BigDecimal;

public interface PaymentService {

    String getPaymentType();

    PaymentResult createPayment(PaymentRequest request);

    PaymentResult queryPayment(String transactionId);

    PaymentResult closePayment(String transactionId);

    PaymentResult refund(RefundRequest request);

    boolean isEnabled();
}
