package com.dealership.service.websocket;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InventoryAlertMessage {
    
    private Long partId;
    private String partCode;
    private String partName;
    private Integer currentStock;
    private Integer minStock;
    private String category;
    private String alertLevel;
}
