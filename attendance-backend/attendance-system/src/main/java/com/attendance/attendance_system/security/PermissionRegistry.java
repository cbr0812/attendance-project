package com.attendance.attendance_system.security;

import com.attendance.attendance_system.entity.SysPermission;
import com.attendance.attendance_system.entity.SysRole;
import com.attendance.attendance_system.entity.SysRolePermission;
import com.attendance.attendance_system.mapper.SysPermissionMapper;
import com.attendance.attendance_system.mapper.SysRoleMapper;
import com.attendance.attendance_system.mapper.SysRolePermissionMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 权限注册表：把 sys_role_permission 全量加载进内存，供 JWT 过滤器
 * 把「角色码」映射为「权限码集合」，用于 Spring Security 的 authority 判断。
 * 懒加载 + 可刷新（角色/权限变更后调用 refresh()）。
 */
@Component
@RequiredArgsConstructor
public class PermissionRegistry {

    private final SysRoleMapper roleMapper;
    private final SysPermissionMapper permissionMapper;
    private final SysRolePermissionMapper rolePermissionMapper;

    /** 角色码 -> 权限码集合 */
    private volatile Map<String, Set<String>> rolePermissions;

    /** 将角色码列表展开为 authority 集合（含角色码本身 + 权限码）。 */
    public Set<String> authoritiesFor(List<String> roles) {
        Map<String, Set<String>> map = rolePermissions;
        if (map == null) {
            refresh();
            map = rolePermissions;
        }
        Set<String> authorities = new HashSet<>();
        if (roles == null) {
            return authorities;
        }
        for (String role : roles) {
            authorities.add(role);
            Set<String> perms = map.get(role);
            if (perms != null) {
                authorities.addAll(perms);
            }
        }
        return authorities;
    }

    /** 重新从数据库加载角色-权限映射。 */
    public synchronized void refresh() {
        List<SysRole> roles = roleMapper.selectList(null);
        List<SysPermission> perms = permissionMapper.selectList(null);
        Map<Long, String> roleCodeById = roles.stream()
                .collect(Collectors.toMap(SysRole::getId, SysRole::getCode));
        Map<Long, String> permCodeById = perms.stream()
                .collect(Collectors.toMap(SysPermission::getId, SysPermission::getCode));

        Map<String, Set<String>> map = new HashMap<>();
        for (SysRolePermission m : rolePermissionMapper.selectList(null)) {
            String roleCode = roleCodeById.get(m.getRoleId());
            String permCode = permCodeById.get(m.getPermissionId());
            if (roleCode != null && permCode != null) {
                map.computeIfAbsent(roleCode, k -> new HashSet<>()).add(permCode);
            }
        }
        this.rolePermissions = map;
    }
}
