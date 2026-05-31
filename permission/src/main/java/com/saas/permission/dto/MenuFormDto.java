package com.saas.permission.dto;

import jakarta.validation.constraints.NotBlank;

import lombok.Data;

@Data
public class MenuFormDto {

    private Long parentId;

    @NotBlank(message = "菜单名称不能为空")
    private String menuName;

    private String path;

    private String component;

    private String perms;

    @NotBlank(message = "菜单类型不能为空")
    private String type;

    private String icon;

    private Integer sortOrder;

    private Integer status;
}
