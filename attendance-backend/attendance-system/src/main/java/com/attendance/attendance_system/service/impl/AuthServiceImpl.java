package com.attendance.attendance_system.service.impl;

import com.attendance.attendance_system.common.BusinessException;
import com.attendance.attendance_system.dto.LoginDTO;
import com.attendance.attendance_system.dto.RegisterDTO;
import com.attendance.attendance_system.entity.SysRole;
import com.attendance.attendance_system.entity.SysUserRole;
import com.attendance.attendance_system.entity.User;
import com.attendance.attendance_system.mapper.SysRoleMapper;
import com.attendance.attendance_system.mapper.SysUserRoleMapper;
import com.attendance.attendance_system.mapper.UserMapper;
import com.attendance.attendance_system.security.JwtUtil;
import com.attendance.attendance_system.security.PermissionRegistry;
import com.attendance.attendance_system.security.UserContext;
import com.attendance.attendance_system.service.AuthService;
import com.attendance.attendance_system.vo.LoginResultVO;
import com.attendance.attendance_system.vo.UserVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 认证服务实现。
 */
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private static final String ROLE_EMPLOYEE = "ROLE_EMPLOYEE";

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final SysUserRoleMapper userRoleMapper;
    private final SysRoleMapper roleMapper;
    private final PermissionRegistry permissionRegistry;

    @Override
    public LoginResultVO login(LoginDTO dto) {
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, dto.getUsername()));
        if (user == null || !passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new BusinessException(400, "用户名或密码错误");
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new BusinessException(403, "账号已被禁用");
        }

        List<String> roles = roleCodes(user.getId());
        List<String> permissions = permissionCodes(roles);
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), roles);

        UserVO userVO = new UserVO();
        userVO.setId(user.getId());
        userVO.setUsername(user.getUsername());
        userVO.setRoles(roles);
        userVO.setPermissions(permissions);

        LoginResultVO result = new LoginResultVO();
        result.setToken(token);
        result.setUser(userVO);
        return result;
    }

    @Override
    public UserVO register(RegisterDTO dto) {
        Long count = userMapper.selectCount(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, dto.getUsername()));
        if (count > 0) {
            throw new BusinessException(400, "用户名已存在");
        }
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setStatus(1);
        userMapper.insert(user);

        assignRole(user.getId(), ROLE_EMPLOYEE);

        UserVO vo = new UserVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setRoles(List.of(ROLE_EMPLOYEE));
        vo.setPermissions(permissionCodes(List.of(ROLE_EMPLOYEE)));
        return vo;
    }

    @Override
    public UserVO me() {
        Long userId = UserContext.userId();
        if (userId == null) {
            throw new BusinessException(401, "未登录");
        }
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        List<String> roles = roleCodes(userId);
        UserVO vo = new UserVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setRoles(roles);
        vo.setPermissions(permissionCodes(roles));
        vo.setStatus(user.getStatus());
        return vo;
    }

    private void assignRole(Long userId, String roleCode) {
        SysRole role = roleMapper.selectOne(new LambdaQueryWrapper<SysRole>()
                .eq(SysRole::getCode, roleCode));
        if (role != null) {
            SysUserRole ur = new SysUserRole();
            ur.setUserId(userId);
            ur.setRoleId(role.getId());
            userRoleMapper.insert(ur);
        }
    }

    private List<String> roleCodes(Long userId) {
        List<SysUserRole> urs = userRoleMapper.selectList(new LambdaQueryWrapper<SysUserRole>()
                .eq(SysUserRole::getUserId, userId));
        if (urs.isEmpty()) {
            return List.of();
        }
        List<Long> roleIds = urs.stream().map(SysUserRole::getRoleId).toList();
        return roleMapper.selectList(new LambdaQueryWrapper<SysRole>()
                        .in(SysRole::getId, roleIds))
                .stream().map(SysRole::getCode).toList();
    }

    private List<String> permissionCodes(List<String> roles) {
        return permissionRegistry.authoritiesFor(roles).stream()
                .filter(c -> !c.startsWith("ROLE_"))
                .sorted()
                .toList();
    }
}
