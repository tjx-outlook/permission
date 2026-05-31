package com.saas.permission.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.saas.permission.dto.Result;
import com.saas.permission.entity.Order;
import com.saas.permission.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/admin/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    /** 全部订单（管理员，支持按用户名搜索） */
    @GetMapping
    public Result<Page<Order>> list(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) String username) {
        return Result.success(orderService.listAll(page, size, username));
    }
}
