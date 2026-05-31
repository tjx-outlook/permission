package com.saas.permission.dto;

import lombok.Data;
import java.util.List;

@Data
public class UserListDto {

    private Long id;

    private String username;

    private String realName;

    private String phone;

    private String role;

    private Integer status;

    private String createTime;

    /** 分配的角色列表 */
    private List<String> roleNames;
}
