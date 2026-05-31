package com.saas.permission.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.saas.permission.dto.AssignMenuDto;
import com.saas.permission.dto.RoleFormDto;
import com.saas.permission.entity.Role;
import com.saas.permission.entity.RoleMenu;
import com.saas.permission.mapper.RoleMapper;
import com.saas.permission.mapper.RoleMenuMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RoleService {

    private final RoleMapper roleMapper;
    private final RoleMenuMapper roleMenuMapper;

    /** 查询所有角色 */
    public List<Role> listAll() {
        LambdaQueryWrapper<Role> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(Role::getCreateTime);
        return roleMapper.selectList(wrapper);
    }

    /** 新增角色 */
    public void add(RoleFormDto dto) {
        LambdaQueryWrapper<Role> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Role::getRoleCode, dto.getRoleCode());
        if (roleMapper.selectCount(wrapper) > 0) {
            throw new RuntimeException("角色编码已存在");
        }

        Role role = new Role();
        role.setRoleCode(dto.getRoleCode());
        role.setRoleName(dto.getRoleName());
        role.setDescription(dto.getDescription());
        role.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);
        roleMapper.insert(role);
    }

    /** 更新角色 */
    public void update(Long id, RoleFormDto dto) {
        Role role = roleMapper.selectById(id);
        if (role == null) {
            throw new RuntimeException("角色不存在");
        }

        LambdaQueryWrapper<Role> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Role::getRoleCode, dto.getRoleCode());
        wrapper.ne(Role::getId, id);
        if (roleMapper.selectCount(wrapper) > 0) {
            throw new RuntimeException("角色编码已存在");
        }

        role.setRoleCode(dto.getRoleCode());
        role.setRoleName(dto.getRoleName());
        role.setDescription(dto.getDescription());
        role.setStatus(dto.getStatus());
        roleMapper.updateById(role);
    }

    /** 删除角色（同时删除关联数据） */
    @Transactional
    public void delete(Long id) {
        roleMapper.deleteById(id);
        LambdaQueryWrapper<RoleMenu> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RoleMenu::getRoleId, id);
        roleMenuMapper.delete(wrapper);
    }

    /** 查询角色已分配的菜单ID列表 */
    public List<Long> getMenuIds(Long roleId) {
        LambdaQueryWrapper<RoleMenu> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RoleMenu::getRoleId, roleId);
        return roleMenuMapper.selectList(wrapper).stream()
                .map(RoleMenu::getMenuId)
                .toList();
    }

    /** 给角色分配菜单权限 */
    @Transactional
    public void assignMenus(AssignMenuDto dto) {
        // 先删除旧的关系
        LambdaQueryWrapper<RoleMenu> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RoleMenu::getRoleId, dto.getRoleId());
        roleMenuMapper.delete(wrapper);

        // 再插入新的关系
        if (dto.getMenuIds() != null) {
            for (Long menuId : dto.getMenuIds()) {
                RoleMenu rm = new RoleMenu();
                rm.setRoleId(dto.getRoleId());
                rm.setMenuId(menuId);
                roleMenuMapper.insert(rm);
            }
        }
    }
}
