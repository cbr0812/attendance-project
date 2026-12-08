package com.attendance.attendance_system.controller;

import com.attendance.attendance_system.common.Result;
import com.attendance.attendance_system.dto.LoginDTO;
import com.attendance.attendance_system.dto.RegisterDTO;
import com.attendance.attendance_system.service.AuthService;
import com.attendance.attendance_system.vo.LoginResultVO;
import com.attendance.attendance_system.vo.UserVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 认证接口。
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /** 当前登录用户信息（角色 + 权限）。 */
    @GetMapping("/me")
    public Result<UserVO> me() {
        return Result.ok(authService.me());
    }

    /** 登录。 */
    @PostMapping("/login")
    public Result<LoginResultVO> login(@Valid @RequestBody LoginDTO dto) {
        return Result.ok(authService.login(dto));
    }

    /** 注册（普通员工账号）。 */
    @PostMapping("/register")
    public Result<UserVO> register(@Valid @RequestBody RegisterDTO dto) {
        return Result.ok(authService.register(dto));
    }
}
