package com.saas.permission.controller;

import com.saas.permission.annotation.Log;
import com.saas.permission.dto.AssignMenuDto;
import com.saas.permission.dto.Result;
import com.saas.permission.dto.RoleFormDto;
import com.saas.permission.entity.Role;
import com.saas.permission.service.RoleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/roles")
@RequiredArgsConstructor
public class RoleController {

    private final RoleService roleService;

    @GetMapping
    public Result<List<Role>> list() {
        return Result.success(roleService.listAll());
    }

    @Log(module = "角色管理", operation = "新增角色")
    @PostMapping
    public Result<Void> add(@Valid @RequestBody RoleFormDto dto) {
        roleService.add(dto);
        return Result.success();
    }

    @Log(module = "角色管理", operation = "编辑角色")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody RoleFormDto dto) {
        roleService.update(id, dto);
        return Result.success();
    }

    @Log(module = "角色管理", operation = "删除角色")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        roleService.delete(id);
        return Result.success();
    }

    @GetMapping("/{id}/menus")
    public Result<List<Long>> getMenus(@PathVariable Long id) {
        return Result.success(roleService.getMenuIds(id));
    }

    @Log(module = "角色管理", operation = "分配菜单权限")
    @PutMapping("/menus")
    public Result<Void> assignMenus(@RequestBody AssignMenuDto dto) {
        roleService.assignMenus(dto);
        return Result.success();
    }
}
