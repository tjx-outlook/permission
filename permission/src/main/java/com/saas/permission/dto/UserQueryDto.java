package com.saas.permission.dto;

import lombok.Data;

@Data
public class UserQueryDto {

    private String username;

    private String phone;

    private Integer status;
}
