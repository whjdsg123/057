package com.dealership.service.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class TechnicianRankVO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long technicianId;
    private String technicianName;
    private Integer orderCount;
    private Double avgRating;
}
