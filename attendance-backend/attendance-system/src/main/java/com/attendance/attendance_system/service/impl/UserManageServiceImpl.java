package com.attendance.attendance_system.service.impl;

import com.attendance.attendance_system.common.BusinessException;
import com.attendance.attendance_system.entity.SysRole;
import com.attendance.attendance_system.entity.SysUserRole;
import com.attendance.attendance_system.entity.User;
import com.attendance.attendance_system.mapper.SysRoleMapper;
import com.attendance.attendance_system.mapper.SysUserRoleMapper;
import com.attendance.attendance_system.mapper.UserMapper;
import com.attendance.attendance_system.security.PermissionRegistry;
import com.attendance.attendance_system.service.UserManageService;
import com.attendance.attendance_system.vo.UserVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 系统管理服务实现。
 */
@Service
@RequiredArgsConstructor
public class UserManageServiceImpl implements UserManageService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final SysUserRoleMapper userRoleMapper;
    private final SysRoleMapper roleMapper;
    private final PermissionRegistry permissionRegistry;

    @Override
    public List<UserVO> listUsers() {
        List<User> users = userMapper.selectList(new LambdaQueryWrapper<User>().orderByAsc(User::getId));
        Map<Long, String> roleCodeById = roleMapper.selectList(null).stream()
                .collect(Collectors.toMap(SysRole::getId, SysRole::getCode));
        Map<Long, List<Long>> roleIdsByUser = userRoleMapper.selectList(null).stream()
                .collect(Collectors.groupingBy(SysUserRole::getUserId,
                        Collectors.mapping(SysUserRole::getRoleId, Collectors.toList())));

        return users.stream().map(u -> {
            UserVO vo = new UserVO();
            vo.setId(u.getId());
            vo.setUsername(u.getUsername());
            List<String> roleCodes = roleIdsByUser.getOrDefault(u.getId(), List.of()).stream()
                    .map(roleCodeById::get)
                    .filter(Objects::nonNull)
                    .toList();
            vo.setRoles(roleCodes);
            vo.setPermissions(permissionCodes(roleCodes));
            vo.setStatus(u.getStatus());
            return vo;
        }).toList();
    }

    @Override
    public void resetPassword(Long userId, String newPassword) {
        User user = requireUser(userId);
        user.setPassword(passwordEncoder.encode(newPassword));
        userMapper.updateById(user);
    }

    @Override
    public void toggleStatus(Long userId, Integer status) {
        User user = requireUser(userId);
        user.setStatus(status != null && status == 0 ? 0 : 1);
        userMapper.updateById(user);
    }

    @Override
    public void assignRoles(Long userId, List<Long> roleIds) {
        requireUser(userId);
        userRoleMapper.delete(new LambdaQueryWrapper<SysUserRole>()
                .eq(SysUserRole::getUserId, userId));
        for (Long roleId : roleIds) {
            SysUserRole ur = new SysUserRole();
            ur.setUserId(userId);
            ur.setRoleId(roleId);
            userRoleMapper.insert(ur);
        }
    }

    private User requireUser(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        return user;
    }

    private List<String> permissionCodes(List<String> roleCodes) {
        return permissionRegistry.authoritiesFor(roleCodes).stream()
                .filter(c -> !c.startsWith("ROLE_"))
                .sorted()
                .toList();
    }
}
