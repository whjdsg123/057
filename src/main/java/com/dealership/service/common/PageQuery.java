package com.dealership.service.common;

import lombok.Data;

import javax.validation.constraints.Min;
import java.io.Serializable;

@Data
public class PageQuery implements Serializable {
    private static final long serialVersionUID = 1L;

    @Min(value = 1, message = "页码不能小于1")
    private Integer current = 1;

    @Min(value = 1, message = "每页条数不能小于1")
    private Integer size = 10;

    private String orderBy;
    private String orderType;
}
