package com.saas.permission.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.saas.permission.dto.TicketFormDto;
import com.saas.permission.entity.Ticket;
import com.saas.permission.mapper.TicketMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TicketService {

    private final TicketMapper ticketMapper;
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /** 全部票种列表 */
    public List<Ticket> listAll() {
        return ticketMapper.selectList(
                new LambdaQueryWrapper<Ticket>().orderByDesc(Ticket::getCreateTime)
        );
    }

    /** 上架中的票种（供用户购买） */
    public List<Ticket> listOnSale() {
        LocalDateTime now = LocalDateTime.now();
        return ticketMapper.selectList(
                new LambdaQueryWrapper<Ticket>()
                        .eq(Ticket::getStatus, 1)
                        .le(Ticket::getStartTime, now)
                        .ge(Ticket::getEndTime, now)
                        .gt(Ticket::getRemainingStock, 0)
                        .orderByDesc(Ticket::getCreateTime)
        );
    }

    /** 新增票种 */
    public void add(TicketFormDto dto) {
        Ticket ticket = new Ticket();
        ticket.setTicketName(dto.getTicketName());
        ticket.setDescription(dto.getDescription());
        ticket.setPrice(dto.getPrice());
        ticket.setTotalStock(dto.getTotalStock());
        ticket.setRemainingStock(dto.getTotalStock()); // 剩余 = 总库存
        if (dto.getStartTime() != null && !dto.getStartTime().isEmpty()) {
            ticket.setStartTime(LocalDateTime.parse(dto.getStartTime(), FMT));
        }
        if (dto.getEndTime() != null && !dto.getEndTime().isEmpty()) {
            ticket.setEndTime(LocalDateTime.parse(dto.getEndTime(), FMT));
        }
        ticket.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);
        ticket.setCreateTime(LocalDateTime.now());
        ticketMapper.insert(ticket);
    }

    /** 编辑票种 */
    public void update(Long id, TicketFormDto dto) {
        Ticket ticket = ticketMapper.selectById(id);
        if (ticket == null) throw new RuntimeException("票种不存在");

        // 如果总库存变化了，同步调整剩余库存
        int diff = dto.getTotalStock() - ticket.getTotalStock();
        int newRemaining = ticket.getRemainingStock() + diff;
        if (newRemaining < 0) newRemaining = 0;

        ticket.setTicketName(dto.getTicketName());
        ticket.setDescription(dto.getDescription());
        ticket.setPrice(dto.getPrice());
        ticket.setTotalStock(dto.getTotalStock());
        ticket.setRemainingStock(newRemaining);
        if (dto.getStartTime() != null && !dto.getStartTime().isEmpty()) {
            ticket.setStartTime(LocalDateTime.parse(dto.getStartTime(), FMT));
        } else {
            ticket.setStartTime(null);
        }
        if (dto.getEndTime() != null && !dto.getEndTime().isEmpty()) {
            ticket.setEndTime(LocalDateTime.parse(dto.getEndTime(), FMT));
        } else {
            ticket.setEndTime(null);
        }
        ticket.setStatus(dto.getStatus());
        ticketMapper.updateById(ticket);
    }

    /** 删除票种 */
    public void delete(Long id) {
        ticketMapper.deleteById(id);
    }

    /** 上架/下架 */
    public void toggleStatus(Long id) {
        Ticket ticket = ticketMapper.selectById(id);
        if (ticket == null) throw new RuntimeException("票种不存在");
        ticket.setStatus(ticket.getStatus() == 1 ? 0 : 1);
        ticketMapper.updateById(ticket);
    }
}
