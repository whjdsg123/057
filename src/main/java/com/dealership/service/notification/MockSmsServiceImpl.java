package com.dealership.service.notification;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;

@Slf4j
@Service("mockSmsService")
public class MockSmsServiceImpl implements SmsService {

    @Override
    public boolean sendSms(String phone, String templateCode, Map<String, String> params) {
        log.info("【模拟短信发送】");
        log.info("  手机号: {}", phone);
        log.info("  模板: {}", templateCode);
        log.info("  参数: {}", params);
        log.info("  【发送成功】");
        return true;
    }

    @Override
    public boolean sendBatchSms(String[] phones, String templateCode, Map<String, String>[] params) {
        for (int i = 0; i < phones.length; i++) {
            Map<String, String> param = params != null && i < params.length ? params[i] : null;
            sendSms(phones[i], templateCode, param);
        }
        return true;
    }

    @Override
    public String getProviderName() {
        return "mock";
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
