package com.dealership.service.notification;

import com.aliyun.dysmsapi20170525.Client;
import com.aliyun.dysmsapi20170525.models.SendSmsRequest;
import com.aliyun.dysmsapi20170525.models.SendSmsResponse;
import com.aliyun.teaopenapi.models.Config;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.Map;

@Slf4j
@Service("aliyunSmsService")
public class AliyunSmsServiceImpl implements SmsService {

    @Value("${sms.aliyun.enabled:false}")
    private Boolean enabled;

    @Value("${sms.aliyun.access-key-id:}")
    private String accessKeyId;

    @Value("${sms.aliyun.access-key-secret:}")
    private String accessKeySecret;

    @Value("${sms.aliyun.sign-name:}")
    private String signName;

    @Value("${sms.aliyun.endpoint:dysmsapi.aliyuncs.com}")
    private String endpoint;

    private Client client;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @PostConstruct
    public void init() {
        if (enabled) {
            try {
                Config config = new Config()
                        .setAccessKeyId(accessKeyId)
                        .setAccessKeySecret(accessKeySecret)
                        .setEndpoint(endpoint);
                client = new Client(config);
                log.info("阿里云短信服务初始化完成");
            } catch (Exception e) {
                log.error("阿里云短信服务初始化失败: {}", e.getMessage());
                enabled = false;
            }
        }
    }

    @Override
    public boolean sendSms(String phone, String templateCode, Map<String, String> params) {
        if (!enabled) {
            log.warn("短信服务未启用，模拟发送: phone={}, template={}, params={}", phone, templateCode, params);
            return true;
        }

        try {
            String templateParam = params != null ? objectMapper.writeValueAsString(params) : "{}";

            SendSmsRequest request = new SendSmsRequest()
                    .setPhoneNumbers(phone)
                    .setSignName(signName)
                    .setTemplateCode(templateCode)
                    .setTemplateParam(templateParam);

            SendSmsResponse response = client.sendSms(request);

            if ("OK".equals(response.getBody().getCode())) {
                log.info("短信发送成功: phone={}, template={}, bizId={}", 
                        phone, templateCode, response.getBody().getBizId());
                return true;
            } else {
                log.error("短信发送失败: phone={}, code={}, message={}", 
                        phone, response.getBody().getCode(), response.getBody().getMessage());
                return false;
            }
        } catch (Exception e) {
            log.error("短信发送异常: phone={}, error={}", phone, e.getMessage(), e);
            return false;
        }
    }

    @Override
    public boolean sendBatchSms(String[] phones, String templateCode, Map<String, String>[] params) {
        if (!enabled) {
            log.warn("短信服务未启用，模拟批量发送: phones={}, template={}", phones, templateCode);
            return true;
        }
        boolean allSuccess = true;
        for (int i = 0; i < phones.length; i++) {
            Map<String, String> param = params != null && i < params.length ? params[i] : null;
            boolean success = sendSms(phones[i], templateCode, param);
            if (!success) {
                allSuccess = false;
            }
        }
        return allSuccess;
    }

    @Override
    public String getProviderName() {
        return "aliyun";
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }
}
