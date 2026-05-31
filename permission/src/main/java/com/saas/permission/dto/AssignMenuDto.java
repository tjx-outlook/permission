package com.saas.permission.dto;

import lombok.Data;
import java.util.List;

@Data
public class AssignMenuDto {

    private Long roleId;

    private List<Long> menuIds;
}
