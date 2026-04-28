package com.dealership.service.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

@Data
public class WorkOrderDetailVO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String orderNo;
    private Long customerId;
    private String customerName;
    private String customerPhone;
    private Long vehicleId;
    private String plateNumber;
    private String brand;
    private String model;
    private Long receptionistId;
    private String receptionistName;
    private Long technicianId;
    private String technicianName;
    private String status;
    private String statusDesc;
    private String faultDescription;
    private BigDecimal estimatedAmount;
    private BigDecimal actualAmount;
    private BigDecimal materialCost;
    private BigDecimal laborCost;
    private java.time.LocalDateTime receptionTime;
    private java.time.LocalDateTime startTime;
    private java.time.LocalDateTime completedTime;
    private String remark;

    private List<RepairItemVO> estimatedItems;
    private List<RepairItemVO> actualItems;
    private List<UsedPartVO> usedParts;
    private BillVO bill;

    @Data
    public static class RepairItemVO implements Serializable {
        private static final long serialVersionUID = 1L;

        private Long id;
        private String itemName;
        private java.math.BigDecimal laborHours;
        private java.math.BigDecimal laborPrice;
        private java.math.BigDecimal laborAmount;
        private Integer quantity;
        private java.math.BigDecimal unitPrice;
        private java.math.BigDecimal totalAmount;
    }

    @Data
    public static class UsedPartVO implements Serializable {
        private static final long serialVersionUID = 1L;

        private Long id;
        private Long partId;
        private String partCode;
        private String partName;
        private String specification;
        private Integer quantity;
        private java.math.BigDecimal unitPrice;
        private java.math.BigDecimal totalAmount;
    }

    @Data
    public static class BillVO implements Serializable {
        private static final long serialVersionUID = 1L;

        private Long id;
        private String billNo;
        private BigDecimal materialCost;
        private BigDecimal laborCost;
        private BigDecimal discountAmount;
        private BigDecimal totalAmount;
        private BigDecimal paidAmount;
        private String status;
        private String statusDesc;
    }
}
