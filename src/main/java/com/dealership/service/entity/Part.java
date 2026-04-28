package com.dealership.service.entity;

import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("part")
public class Part implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String partCode;
    private String partName;
    private String category;
    private String brand;
    private String specification;
    private String unit;
    private BigDecimal retailPrice;
    private BigDecimal costPrice;
    private Integer minStock;
    private Integer maxStock;
    private String description;
    private String image;
    private Integer status;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
    @TableLogic
    private Integer deleted;
}
