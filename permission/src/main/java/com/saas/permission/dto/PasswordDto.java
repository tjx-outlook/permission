package com.saas.permission.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class PasswordDto {

    @NotBlank(message = "新密码不能为空")
    private String password;
}
