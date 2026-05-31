package com.saas.permission.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.saas.permission.dto.OperLogQueryDto;
import com.saas.permission.dto.Result;
import com.saas.permission.entity.OperLog;
import com.saas.permission.service.OperLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/logs")
@RequiredArgsConstructor
public class OperLogController {

    private final OperLogService operLogService;

    /** 日志列表（分页 + 搜索） */
    @GetMapping
    public Result<Page<OperLog>> list(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size,
            OperLogQueryDto query) {
        return Result.success(operLogService.list(page, size, query));
    }

    /** 清空日志 */
    @DeleteMapping
    public Result<Void> clear() {
        operLogService.clear();
        return Result.success();
    }
}
