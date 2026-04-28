package com.dealership.service.websocket;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;

@Getter
@Setter
@ToString
public class WebSocketMessage<T> {
    
    private String type;
    private T data;
    private LocalDateTime timestamp;
    private String message;

    public WebSocketMessage() {
        this.timestamp = LocalDateTime.now();
    }

    public WebSocketMessage(String type, T data) {
        this.type = type;
        this.data = data;
        this.timestamp = LocalDateTime.now();
    }

    public WebSocketMessage(String type, T data, String message) {
        this.type = type;
        this.data = data;
        this.message = message;
        this.timestamp = LocalDateTime.now();
    }
}
