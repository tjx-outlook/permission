package com.saas.permission.dto;

import lombok.Data;

@Data
public class OperLogQueryDto {

    private String username;

    private String module;

    private String operation;
}
