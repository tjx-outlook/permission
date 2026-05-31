package com.saas.permission.dto;

import lombok.Data;
import java.util.List;

@Data
public class AssignRoleDto {

    private Long userId;

    private List<Long> roleIds;
}
