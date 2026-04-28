package com.dealership.service.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class TopPartVO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long partId;
    private String partCode;
    private String partName;
    private Integer totalQuantity;
}
