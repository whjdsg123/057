package com.dealership.service.entity;

import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("review")
public class Review implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long orderId;
    private Long customerId;
    private Long technicianId;
    private Integer rating;
    private String content;
    private String images;
    private Integer isAnonymous;
    private String replyContent;
    private LocalDateTime replyTime;
    private Long replierId;
    private Integer status;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
    @TableLogic
    private Integer deleted;
}
