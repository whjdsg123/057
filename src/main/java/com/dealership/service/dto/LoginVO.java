package com.dealership.service.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class LoginVO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long userId;
    private String username;
    private String realName;
    private String token;
    private String roles;
}
