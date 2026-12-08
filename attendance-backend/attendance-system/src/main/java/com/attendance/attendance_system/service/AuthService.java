package com.attendance.attendance_system.service;

import com.attendance.attendance_system.dto.LoginDTO;
import com.attendance.attendance_system.dto.RegisterDTO;
import com.attendance.attendance_system.vo.LoginResultVO;
import com.attendance.attendance_system.vo.UserVO;

/**
 * 认证服务。
 */
public interface AuthService {

    /** 登录，成功返回 token 与用户信息。 */
    LoginResultVO login(LoginDTO dto);

    /** 注册，创建普通员工账号。 */
    UserVO register(RegisterDTO dto);

    /** 获取当前登录用户信息（角色 + 权限）。 */
    UserVO me();
}
