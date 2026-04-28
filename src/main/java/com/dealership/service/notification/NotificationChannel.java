package com.dealership.service.notification;

import lombok.Getter;

@Getter
public enum NotificationChannel {
    
    SMS("短信"),
    EMAIL("邮件"),
    WEBSOCKET("WebSocket推送"),
    ALL("全部");
    
    private final String description;
    
    NotificationChannel(String description) {
        this.description = description;
    }
}
