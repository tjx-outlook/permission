package com.saas.permission.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.Version;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("ticket")
public class Ticket {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 票种名称 */
    private String ticketName;

    /** 描述 */
    private String description;

    /** 价格 */
    private BigDecimal price;

    /** 总库存 */
    private Integer totalStock;

    /** 剩余库存 */
    private Integer remainingStock;

    /** 售卖开始时间 */
    private LocalDateTime startTime;

    /** 售卖结束时间 */
    private LocalDateTime endTime;

    /** 状态: 1=上架, 0=下架 */
    private Integer status;

    /** 乐观锁版本号 */
    @Version
    private Integer version;

    /** 创建时间 */
    private LocalDateTime createTime;
}
