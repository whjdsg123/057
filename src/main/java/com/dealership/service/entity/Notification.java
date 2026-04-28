package com.dealership.service.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("notification")
public class Notification implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String title;
    private String content;
    private String type;
    private String receiverType;
    private Long receiverId;
    private Integer isRead;
    private LocalDateTime readTime;
    private String relatedType;
    private Long relatedId;
    private LocalDateTime createdTime;
}
