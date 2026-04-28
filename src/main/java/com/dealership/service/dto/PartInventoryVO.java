package com.dealership.service.dto;

import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class PartInventoryVO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long partId;
    private String partCode;
    private String partName;
    private String category;
    private String brand;
    private String specification;
    private String unit;
    private BigDecimal retailPrice;
    private BigDecimal costPrice;
    private Integer minStock;
    private Integer quantity;
    private Integer lockedQuantity;
    private Integer availableQuantity;
    private java.time.LocalDateTime lastInTime;
    private java.time.LocalDateTime lastOutTime;
}
