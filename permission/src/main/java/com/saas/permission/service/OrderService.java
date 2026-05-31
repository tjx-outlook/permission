package com.saas.permission.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.saas.permission.entity.Order;
import com.saas.permission.entity.Ticket;
import com.saas.permission.entity.User;
import com.saas.permission.mapper.OrderMapper;
import com.saas.permission.mapper.TicketMapper;
import com.saas.permission.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final TicketMapper ticketMapper;
    private final OrderMapper orderMapper;
    private final UserMapper userMapper;

    /**
     * 抢票（乐观锁扣库存）
     */
    @Transactional
    public String purchase(Long ticketId, String username) {
        // 1. 查票种
        Ticket ticket = ticketMapper.selectById(ticketId);
        if (ticket == null) {
            throw new RuntimeException("票种不存在");
        }
        if (ticket.getStatus() != 1) {
            throw new RuntimeException("票种已下架");
        }
        LocalDateTime now = LocalDateTime.now();
        if (ticket.getStartTime() != null && now.isBefore(ticket.getStartTime())) {
            throw new RuntimeException("抢票尚未开始");
        }
        if (ticket.getEndTime() != null && now.isAfter(ticket.getEndTime())) {
            throw new RuntimeException("抢票已结束");
        }

        // 2. 查用户
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, username)
        );
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        // 3. 乐观锁扣库存
        UpdateWrapper<Ticket> uw = new UpdateWrapper<>();
        uw.eq("id", ticketId)
          .eq("version", ticket.getVersion())    // 乐观锁条件
          .gt("remaining_stock", 0);              // 库存 > 0
        uw.setSql("remaining_stock = remaining_stock - 1");
        uw.setSql("version = version + 1");

        int rows = ticketMapper.update(null, uw);
        if (rows == 0) {
            log.warn("用户 {} 抢票失败，库存不足或版本冲突", username);
            throw new RuntimeException("手慢了，票已被抢光");
        }

        // 4. 创建订单
        Order order = new Order();
        order.setUserId(user.getId());
        order.setUsername(username);
        order.setTicketId(ticketId);
        order.setTicketName(ticket.getTicketName());
        order.setPrice(ticket.getPrice());
        order.setStatus("SUCCESS");
        order.setCreateTime(LocalDateTime.now());
        orderMapper.insert(order);

        log.info("用户 {} 成功抢到 {} 一张", username, ticket.getTicketName());
        return "抢票成功！" + ticket.getTicketName();
    }

    /** 当前用户的订单 */
    public Page<Order> myOrders(String username, long page, long size) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getUsername, username)
               .orderByDesc(Order::getCreateTime);
        return orderMapper.selectPage(new Page<>(page, size), wrapper);
    }

    /** 全部订单（管理员） */
    public Page<Order> listAll(long page, long size, String username) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        if (username != null && !username.isEmpty()) {
            wrapper.like(Order::getUsername, username);
        }
        wrapper.orderByDesc(Order::getCreateTime);
        return orderMapper.selectPage(new Page<>(page, size), wrapper);
    }
}
