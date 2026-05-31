package com.saas.permission.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.saas.permission.annotation.Log;
import com.saas.permission.dto.Result;
import com.saas.permission.entity.Order;
import com.saas.permission.entity.Ticket;
import com.saas.permission.service.OrderService;
import com.saas.permission.service.TicketService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class PurchaseController {

    private final TicketService ticketService;
    private final OrderService orderService;

    /** 在售票种（供用户购买） */
    @GetMapping("/tickets/on-sale")
    public Result<List<Ticket>> onSale() {
        return Result.success(ticketService.listOnSale());
    }

    /** 抢票 */
    @Log(module = "抢票", operation = "提交抢票")
    @PostMapping("/tickets/{ticketId}/buy")
    public Result<String> buy(@PathVariable Long ticketId) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        String msg = orderService.purchase(ticketId, username);
        return Result.success(msg);
    }

    /** 我的订单 */
    @GetMapping("/orders/my")
    public Result<Page<Order>> myOrders(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return Result.success(orderService.myOrders(username, page, size));
    }
}
