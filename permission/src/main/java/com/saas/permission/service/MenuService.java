package com.saas.permission.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.saas.permission.dto.MenuFormDto;
import com.saas.permission.dto.MenuTreeDto;
import com.saas.permission.entity.Menu;
import com.saas.permission.entity.RoleMenu;
import com.saas.permission.mapper.MenuMapper;
import com.saas.permission.mapper.RoleMenuMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;



@Service
@RequiredArgsConstructor
public class MenuService {

    private final MenuMapper menuMapper;
    private final RoleMenuMapper roleMenuMapper;

    /** 获取菜单树（全部） */
    public List<MenuTreeDto> getTree() {
        List<Menu> all = menuMapper.selectList(
                new LambdaQueryWrapper<Menu>().orderByAsc(Menu::getSortOrder)
        );
        return buildTree(all, 0L);
    }

    /** 获取某角色的菜单树 */
    public List<MenuTreeDto> getTreeByRole(Long roleId) {
        return getTree();
    }

    /** 获取某角色的菜单ID列表 */
    public List<Long> getMenuIdsByRole(Long roleId) {
        return roleMenuMapper.selectList(
                new LambdaQueryWrapper<RoleMenu>().eq(RoleMenu::getRoleId, roleId)
        ).stream().map(RoleMenu::getMenuId).toList();
    }

    /** 新增菜单 */
    public void add(MenuFormDto dto) {
        Menu menu = toEntity(dto);
        menuMapper.insert(menu);
    }

    /** 更新菜单 */
    public void update(Long id, MenuFormDto dto) {
        Menu menu = menuMapper.selectById(id);
        if (menu == null) {
            throw new RuntimeException("菜单不存在");
        }
        Menu updated = toEntity(dto);
        updated.setId(id);
        menuMapper.updateById(updated);
    }

    /** 删除菜单（级联删除子菜单 + 关联数据） */
    @Transactional
    public void delete(Long id) {
        // 递归删除子菜单
        List<Menu> children = menuMapper.selectList(
                new LambdaQueryWrapper<Menu>().eq(Menu::getParentId, id)
        );
        for (Menu child : children) {
            delete(child.getId());
        }
        // 删除关联数据
        roleMenuMapper.delete(new LambdaQueryWrapper<RoleMenu>().eq(RoleMenu::getMenuId, id));
        // 删除自身
        menuMapper.deleteById(id);
    }

    /**
     * 递归构建菜单树
     */
    private List<MenuTreeDto> buildTree(List<Menu> all, Long parentId) {
        List<MenuTreeDto> tree = new ArrayList<>();
        for (Menu menu : all) {
            if (menu.getParentId().equals(parentId)) {
                MenuTreeDto dto = toDto(menu);
                dto.setChildren(buildTree(all, menu.getId()));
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

    private Menu toEntity(MenuFormDto dto) {
        Menu menu = new Menu();
        menu.setParentId(dto.getParentId() != null ? dto.getParentId() : 0L);
        menu.setMenuName(dto.getMenuName());
        menu.setPath(dto.getPath());
        menu.setComponent(dto.getComponent());
        menu.setPerms(dto.getPerms());
        menu.setType(dto.getType());
        menu.setIcon(dto.getIcon());
        menu.setSortOrder(dto.getSortOrder() != null ? dto.getSortOrder() : 0);
        menu.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);
        return menu;
    }
}
