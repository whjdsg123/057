package com.dealership.service.payment;

import com.dealership.service.common.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class PaymentServiceFactory {

    private final Map<String, PaymentService> serviceMap = new HashMap<>();

    @Value("${payment.default:MOCK}")
    private String defaultPaymentType;

    @Autowired(required = false)
    private List<PaymentService> paymentServices;

    @PostConstruct
    public void init() {
        if (paymentServices != null) {
            for (PaymentService service : paymentServices) {
                serviceMap.put(service.getPaymentType().toUpperCase(), service);
                log.info("注册支付服务: {}", service.getPaymentType());
            }
        }
        log.info("支付服务工厂初始化完成，默认支付方式: {}", defaultPaymentType);
    }

    public PaymentService getPaymentService(String paymentType) {
        if (paymentType == null || paymentType.isEmpty()) {
            paymentType = defaultPaymentType;
        }
        
        PaymentService service = serviceMap.get(paymentType.toUpperCase());
        if (service == null) {
            throw new BusinessException("不支持的支付方式: " + paymentType);
        }
        
        if (!service.isEnabled()) {
            throw new BusinessException("支付服务未启用: " + paymentType);
        }
        
        return service;
    }

    public Map<String, PaymentService> getAllServices() {
        return new HashMap<>(serviceMap);
    }
}
