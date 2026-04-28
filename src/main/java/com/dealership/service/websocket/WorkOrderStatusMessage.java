package com.dealership.service.websocket;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class WorkOrderStatusMessage {
    
    private Long orderId;
    private String orderNo;
    private String oldStatus;
    private String newStatus;
    private String oldStatusDesc;
    private String newStatusDesc;
    private String operatorName;
    private String message;
}
