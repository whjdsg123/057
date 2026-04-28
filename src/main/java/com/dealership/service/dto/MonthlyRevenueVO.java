package com.dealership.service.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class MonthlyRevenueVO implements Serializable {
    private static final long serialVersionUID = 1L;

    private String month;
    private BigDecimal totalAmount;
    private BigDecimal materialCost;
    private BigDecimal laborCost;
    private Integer orderCount;
}
