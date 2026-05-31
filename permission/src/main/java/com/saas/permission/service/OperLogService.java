package com.saas.permission.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.saas.permission.dto.OperLogQueryDto;
import com.saas.permission.entity.OperLog;
import com.saas.permission.mapper.OperLogMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Slf4j
@Service
@RequiredArgsConstructor
public class OperLogService {

    private final OperLogMapper operLogMapper;

    /** 保存日志（异步，失败不抛异常） */
    @Async
    public void save(OperLog operLog) {
        try {
            operLogMapper.insert(operLog);
        } catch (Exception e) {
            log.error("操作日志入库失败: {}", e.getMessage());
        }
    }

    /** 分页查询 */
    public Page<OperLog> list(long page, long size, OperLogQueryDto query) {
        LambdaQueryWrapper<OperLog> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(query.getUsername())) {
            wrapper.like(OperLog::getUsername, query.getUsername());
        }
        if (StringUtils.hasText(query.getModule())) {
            wrapper.eq(OperLog::getModule, query.getModule());
        }
        if (StringUtils.hasText(query.getOperation())) {
            wrapper.eq(OperLog::getOperation, query.getOperation());
        }
        wrapper.orderByDesc(OperLog::getCreateTime);
        return operLogMapper.selectPage(new Page<>(page, size), wrapper);
    }

    /** 清空日志 */
    public void clear() {
        operLogMapper.delete(new LambdaQueryWrapper<>());
    }
}
