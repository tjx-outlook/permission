package com.saas.permission.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.saas.permission.dto.*;
import com.saas.permission.entity.Role;
import com.saas.permission.entity.User;
import com.saas.permission.entity.UserRole;
import com.saas.permission.mapper.RoleMapper;
import com.saas.permission.mapper.UserMapper;
import com.saas.permission.mapper.UserRoleMapper;
import com.saas.permission.utils.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserMapper userMapper;
    private final RoleMapper roleMapper;
    private final UserRoleMapper userRoleMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    // ============================================================
    // 认证相关
    // ============================================================

    /** 用户注册 */
    public void register(RegisterDto dto) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, dto.getUsername());
        if (userMapper.selectCount(wrapper) > 0) {
            throw new RuntimeException("用户名已存在");
        }

        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setRole(dto.getRole() != null ? dto.getRole() : "user");
        user.setStatus(1);
        user.setCreateTime(LocalDateTime.now());
        userMapper.insert(user);
    }

    /** 用户登录 */
    public LoginRespDto login(LoginDto dto) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, dto.getUsername());
        User user = userMapper.selectOne(wrapper);

        if (user == null) {
            throw new RuntimeException("用户名或密码错误");
        }
        if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new RuntimeException("用户名或密码错误");
        }
        if (user.getStatus() == null || user.getStatus() != 1) {
            throw new RuntimeException("账号已被禁用，请联系管理员");
        }

        String token = jwtUtil.generateToken(user.getUsername(), user.getRole());

        LoginRespDto resp = new LoginRespDto();
        resp.setToken(token);
        resp.setRole(user.getRole());
        return resp;
    }

    // ============================================================
    // 用户管理 CRUD
    // ============================================================

    /** 用户列表（分页 + 条件搜索） */
    public Page<UserListDto> list(long page, long size, UserQueryDto query) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(query.getUsername())) {
            wrapper.like(User::getUsername, query.getUsername());
        }
        if (StringUtils.hasText(query.getPhone())) {
            wrapper.like(User::getPhone, query.getPhone());
        }
        if (query.getStatus() != null) {
            wrapper.eq(User::getStatus, query.getStatus());
        }
        wrapper.orderByDesc(User::getCreateTime);

        Page<User> userPage = userMapper.selectPage(new Page<>(page, size), wrapper);

        // 转换为 UserListDto，填充角色名称
        Page<UserListDto> dtoPage = new Page<>(page, size, userPage.getTotal());
        List<UserListDto> records = userPage.getRecords().stream().map(u -> {
            UserListDto dto = new UserListDto();
            dto.setId(u.getId());
            dto.setUsername(u.getUsername());
            dto.setRealName(u.getRealName());
            dto.setPhone(u.getPhone());
            dto.setRole(u.getRole());
            dto.setStatus(u.getStatus());
            dto.setCreateTime(u.getCreateTime() != null ? u.getCreateTime().toString() : null);

            // 查询关联的角色
            List<Long> roleIds = userRoleMapper.selectList(
                    new LambdaQueryWrapper<UserRole>().eq(UserRole::getUserId, u.getId())
            ).stream().map(UserRole::getRoleId).toList();

            if (!roleIds.isEmpty()) {
                dto.setRoleNames(roleMapper.selectBatchIds(roleIds).stream()
                        .map(Role::getRoleName).collect(Collectors.toList()));
            } else {
                dto.setRoleNames(new ArrayList<>());
            }
            return dto;
        }).collect(Collectors.toList());

        dtoPage.setRecords(records);
        return dtoPage;
    }

    /** 新增用户（管理员创建） */
    public void add(UserFormDto dto) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, dto.getUsername());
        if (userMapper.selectCount(wrapper) > 0) {
            throw new RuntimeException("用户名已存在");
        }

        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(
                StringUtils.hasText(dto.getPassword()) ? dto.getPassword() : "123456"
        ));
        user.setRealName(dto.getRealName());
        user.setPhone(dto.getPhone());
        user.setRole(dto.getRole() != null ? dto.getRole() : "user");
        user.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);
        user.setCreateTime(LocalDateTime.now());
        userMapper.insert(user);
    }

    /** 编辑用户 */
    public void update(Long id, UserFormDto dto) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        // 检查用户名是否被其他用户占用
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, dto.getUsername());
        wrapper.ne(User::getId, id);
        if (userMapper.selectCount(wrapper) > 0) {
            throw new RuntimeException("用户名已被占用");
        }

        user.setUsername(dto.getUsername());
        user.setRealName(dto.getRealName());
        user.setPhone(dto.getPhone());
        user.setRole(dto.getRole());
        user.setStatus(dto.getStatus());
        userMapper.updateById(user);
    }

    /** 删除用户 */
    @Transactional
    public void delete(Long id) {
        userMapper.deleteById(id);
        // 删除用户角色关联
        userRoleMapper.delete(
                new LambdaQueryWrapper<UserRole>().eq(UserRole::getUserId, id)
        );
    }

    /** 重置密码 */
    public void resetPassword(Long id, PasswordDto dto) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        userMapper.updateById(user);
    }

    /** 切换用户状态 */
    public void toggleStatus(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        user.setStatus(user.getStatus() == 1 ? 0 : 1);
        userMapper.updateById(user);
    }

    // ============================================================
    // 角色分配
    // ============================================================

    /** 获取用户已分配的角色ID列表 */
    public List<Long> getRoleIds(Long userId) {
        return userRoleMapper.selectList(
                new LambdaQueryWrapper<UserRole>().eq(UserRole::getUserId, userId)
        ).stream().map(UserRole::getRoleId).toList();
    }

    /** 给用户分配角色 */
    @Transactional
    public void assignRoles(AssignRoleDto dto) {
        // 删除旧关系
        userRoleMapper.delete(
                new LambdaQueryWrapper<UserRole>().eq(UserRole::getUserId, dto.getUserId())
        );
        // 插入新关系
        if (dto.getRoleIds() != null) {
            for (Long roleId : dto.getRoleIds()) {
                UserRole ur = new UserRole();
                ur.setUserId(dto.getUserId());
                ur.setRoleId(roleId);
                userRoleMapper.insert(ur);
            }
        }
    }
}
