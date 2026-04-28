package com.dealership.service.notification;

import lombok.Builder;
import lombok.Data;

import java.util.Map;

@Data
@Builder
public class NotificationMessage {
    
    private NotificationType type;
    private NotificationChannel channel;
    
    private String toUser;
    private String toEmail;
    private String toPhone;
    
    private String title;
    private String content;
    private String templateCode;
    
    private Map<String, String> templateParams;
    private String htmlTemplate;
    private Map<String, Object> templateVariables;
    
    private String relatedType;
    private Long relatedId;
    
    private boolean urgent;
}
