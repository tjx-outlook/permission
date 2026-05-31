package com.saas.permission.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UserFormDto {

    @NotBlank(message = "用户名不能为空")
    private String username;

    private String password;

    private String realName;

    private String phone;

    private String role;

    private Integer status;
}
