package com.saas.permission.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("menu")
public class Menu {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long parentId;

    private String menuName;

    private String path;

    private String component;

    private String perms;

    /** 类型: M=目录, C=菜单, B=按钮 */
    private String type;

    private String icon;

    private Integer sortOrder;

    private Integer status;

    private LocalDateTime createTime;
}
