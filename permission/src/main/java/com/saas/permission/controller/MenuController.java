package com.saas.permission.controller;

import com.saas.permission.annotation.Log;
import com.saas.permission.dto.MenuFormDto;
import com.saas.permission.dto.MenuTreeDto;
import com.saas.permission.dto.Result;
import com.saas.permission.service.MenuService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/menus")
@RequiredArgsConstructor
public class MenuController {

    private final MenuService menuService;

    @GetMapping("/tree")
    public Result<List<MenuTreeDto>> tree() {
        return Result.success(menuService.getTree());
    }

    @Log(module = "菜单管理", operation = "新增菜单")
    @PostMapping
    public Result<Void> add(@Valid @RequestBody MenuFormDto dto) {
        menuService.add(dto);
        return Result.success();
    }

    @Log(module = "菜单管理", operation = "编辑菜单")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody MenuFormDto dto) {
        menuService.update(id, dto);
        return Result.success();
    }

    @Log(module = "菜单管理", operation = "删除菜单")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        menuService.delete(id);
        return Result.success();
    }
}
