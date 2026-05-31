package com.saas.permission.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.saas.permission.annotation.Log;
import com.saas.permission.dto.*;
import com.saas.permission.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping
    public Result<Page<UserListDto>> list(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size,
            UserQueryDto query) {
        return Result.success(userService.list(page, size, query));
    }

    @Log(module = "用户管理", operation = "新增用户")
    @PostMapping
    public Result<Void> add(@Valid @RequestBody UserFormDto dto) {
        userService.add(dto);
        return Result.success();
    }

    @Log(module = "用户管理", operation = "编辑用户")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody UserFormDto dto) {
        userService.update(id, dto);
        return Result.success();
    }

    @Log(module = "用户管理", operation = "删除用户")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        userService.delete(id);
        return Result.success();
    }

    @Log(module = "用户管理", operation = "重置密码")
    @PutMapping("/{id}/password")
    public Result<Void> resetPassword(@PathVariable Long id, @Valid @RequestBody PasswordDto dto) {
        userService.resetPassword(id, dto);
        return Result.success();
    }

    @Log(module = "用户管理", operation = "启用/禁用")
    @PutMapping("/{id}/status")
    public Result<Void> toggleStatus(@PathVariable Long id) {
        userService.toggleStatus(id);
        return Result.success();
    }

    @GetMapping("/{id}/roles")
    public Result<List<Long>> getRoles(@PathVariable Long id) {
        return Result.success(userService.getRoleIds(id));
    }

    @Log(module = "用户管理", operation = "分配角色")
    @PutMapping("/roles")
    public Result<Void> assignRoles(@RequestBody AssignRoleDto dto) {
        userService.assignRoles(dto);
        return Result.success();
    }
}
