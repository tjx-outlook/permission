package com.saas.permission.controller;

import com.saas.permission.annotation.Log;
import com.saas.permission.dto.Result;
import com.saas.permission.dto.TicketFormDto;
import com.saas.permission.entity.Ticket;
import com.saas.permission.service.TicketService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/tickets")
@RequiredArgsConstructor
public class TicketController {

    private final TicketService ticketService;

    /** 全部票种 */
    @GetMapping
    public Result<List<Ticket>> list() {
        return Result.success(ticketService.listAll());
    }

    /** 新增票种 */
    @Log(module = "票务管理", operation = "新增票种")
    @PostMapping
    public Result<Void> add(@Valid @RequestBody TicketFormDto dto) {
        ticketService.add(dto);
        return Result.success();
    }

    /** 编辑票种 */
    @Log(module = "票务管理", operation = "编辑票种")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody TicketFormDto dto) {
        ticketService.update(id, dto);
        return Result.success();
    }

    /** 删除票种 */
    @Log(module = "票务管理", operation = "删除票种")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        ticketService.delete(id);
        return Result.success();
    }

    // ===== 公开接口 =====

    /** 在售票种（任何登录用户可查看） */
    @GetMapping("/on-sale")
    public Result<List<Ticket>> onSale() {
        return Result.success(ticketService.listOnSale());
    }

    /** 上架/下架 */
    @Log(module = "票务管理", operation = "上下架")
    @PutMapping("/{id}/status")
    public Result<Void> toggleStatus(@PathVariable Long id) {
        ticketService.toggleStatus(id);
        return Result.success();
    }
}
