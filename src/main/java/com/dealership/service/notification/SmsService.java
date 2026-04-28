package com.dealership.service.notification;

import java.util.Map;

public interface SmsService {

    boolean sendSms(String phone, String templateCode, Map<String, String> params);

    boolean sendBatchSms(String[] phones, String templateCode, Map<String, String>[] params);

    String getProviderName();

    boolean isEnabled();
}
