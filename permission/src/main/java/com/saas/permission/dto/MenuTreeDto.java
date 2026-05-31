package com.saas.permission.dto;

import lombok.Data;
import java.util.List;

@Data
public class MenuTreeDto {

    private Long id;

    private Long parentId;

    private String menuName;

    private String path;

    private String component;

    private String perms;

    private String type;

    private String icon;

    private Integer sortOrder;

    private Integer status;

    private List<MenuTreeDto> children;
}
