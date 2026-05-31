package com.saas.permission.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.saas.permission.dto.*;
import com.saas.permission.entity.Menu;
import com.saas.permission.entity.RoleMenu;
import com.saas.permission.entity.User;
import com.saas.permission.entity.UserRole;
import com.saas.permission.mapper.MenuMapper;
import com.saas.permission.mapper.RoleMenuMapper;
import com.saas.permission.mapper.RoleMapper;
import com.saas.permission.mapper.UserMapper;
import com.saas.permission.mapper.UserRoleMapper;
import com.saas.permission.service.MenuService;
import com.saas.permission.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import lombok.extern.slf4j.Slf4j;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;
    private final UserMapper userMapper;
    private final RoleMapper roleMapper;
    private final UserRoleMapper userRoleMapper;
    private final RoleMenuMapper roleMenuMapper;
    private final MenuMapper menuMapper;
    private final MenuService menuService;

    /** 用户注册 */
    @PostMapping("/register")
    public Result<Void> register(@Valid @RequestBody RegisterDto dto) {
        userService.register(dto);
        return Result.success();
    }

    /** 用户登录 */
    @PostMapping("/login")
    public Result<LoginRespDto> login(@Valid @RequestBody LoginDto dto) {
        LoginRespDto resp = userService.login(dto);
        return Result.success(resp);
    }

    /**
     * 获取当前登录用户的菜单树（用于前端动态生成侧边栏）
     */
    @GetMapping("/user/menus")
    public Result<List<MenuTreeDto>> userMenus() {
        // 从 SecurityContext 获取当前用户名
        String username = SecurityContextHolder.getContext().getAuthentication().getName();

        // 查找用户
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, username)
        );
        if (user == null) {
            return Result.success(Collections.emptyList());
        }

        // 收集用户的所有角色ID（user_role 表 + user.role 字段）
        Set<Long> roleIds = new HashSet<>();

        // 从 user_role 表获取
        List<UserRole> userRoles = userRoleMapper.selectList(
                new LambdaQueryWrapper<UserRole>().eq(UserRole::getUserId, user.getId())
        );
        userRoles.forEach(ur -> roleIds.add(ur.getRoleId()));

        // 从 user.role 字段获取（role_code 匹配 role 表）
        if (user.getRole() != null) {
            roleMapper.selectList(
                    new LambdaQueryWrapper<com.saas.permission.entity.Role>()
                            .eq(com.saas.permission.entity.Role::getRoleCode, user.getRole())
            ).forEach(r -> roleIds.add(r.getId()));
        }

        log.info("用户 {} (role字段={}) 的 roleIds: {}", username, user.getRole(), roleIds);

        if (roleIds.isEmpty()) {
            return Result.success(Collections.emptyList());
        }

        // 获取所有角色拥有的菜单ID
        Set<Long> menuIds = new HashSet<>();
        for (Long roleId : roleIds) {
            roleMenuMapper.selectList(
                    new LambdaQueryWrapper<RoleMenu>().eq(RoleMenu::getRoleId, roleId)
            ).forEach(rm -> menuIds.add(rm.getMenuId()));
        }

        log.info("用户 {} 的 menuIds (expand前): {}", username, menuIds);

        if (menuIds.isEmpty()) {
            return Result.success(Collections.emptyList());
        }

        // 补充所有父级菜单ID（保证目录节点也被包含）
        List<Menu> allMenus = menuMapper.selectList(null);
        Set<Long> expandedIds = new HashSet<>(menuIds);
        for (Menu menu : allMenus) {
            if (menuIds.contains(menu.getId())) {
                // 向上递归添加父节点
                addParentIds(allMenus, menu.getParentId(), expandedIds);
            }
        }

        // 获取菜单并过滤
        List<Menu> userMenus = allMenus.stream()
                .filter(m -> expandedIds.contains(m.getId()))
                .sorted(Comparator.comparingInt(Menu::getSortOrder))
                .collect(Collectors.toList());

        log.info("用户 {} 的 expandedIds: {}, 最终菜单数: {}", username, expandedIds, userMenus.size());

        List<MenuTreeDto> tree = buildTree(userMenus, 0L);

        log.info("用户 {} 的菜单树: {}", username,
                tree.stream().map(m -> m.getMenuName() + "(" + m.getChildren().size() + "个子)").toList());

        return Result.success(tree);
    }

    private void addParentIds(List<Menu> allMenus, Long parentId, Set<Long> result) {
        if (parentId == null || parentId == 0) return;
        result.add(parentId);
        for (Menu m : allMenus) {
            if (m.getId().equals(parentId)) {
                addParentIds(allMenus, m.getParentId(), result);
                break;
            }
        }
    }

    private List<MenuTreeDto> buildTree(List<Menu> menus, Long parentId) {
        List<MenuTreeDto> tree = new ArrayList<>();
        for (Menu menu : menus) {
            if (menu.getParentId().equals(parentId) && !"B".equals(menu.getType())) {
                MenuTreeDto dto = toDto(menu);
                dto.setChildren(buildTree(menus, menu.getId()));
                tree.add(dto);
            }
        }
        return tree;
    }

    private MenuTreeDto toDto(Menu menu) {
        MenuTreeDto dto = new MenuTreeDto();
        dto.setId(menu.getId());
        dto.setParentId(menu.getParentId());
        dto.setMenuName(menu.getMenuName());
        dto.setPath(menu.getPath());
        dto.setComponent(menu.getComponent());
        dto.setPerms(menu.getPerms());
        dto.setType(menu.getType());
        dto.setIcon(menu.getIcon());
        dto.setSortOrder(menu.getSortOrder());
        dto.setStatus(menu.getStatus());
        return dto;
    }
}
