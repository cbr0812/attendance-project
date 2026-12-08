package com.attendance.attendance_system.controller;

import com.attendance.attendance_system.common.OperationLog;
import com.attendance.attendance_system.common.Result;
import com.attendance.attendance_system.dto.AssignRoleDTO;
import com.attendance.attendance_system.dto.ResetPasswordDTO;
import com.attendance.attendance_system.service.UserManageService;
import com.attendance.attendance_system.vo.UserVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 系统管理（账号/角色）接口。
 */
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserManageController {

    private final UserManageService userManageService;

    /** 用户列表（含角色/权限）。 */
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('user:manage')")
    public Result<List<UserVO>> list() {
        return Result.ok(userManageService.listUsers());
    }

    /** 重置密码。 */
    @PutMapping("/{id}/password")
    @PreAuthorize("hasAuthority('user:manage')")
    @OperationLog(module = "系统管理", operation = "重置密码")
    public Result<Void> resetPassword(@PathVariable Long id, @Valid @RequestBody ResetPasswordDTO dto) {
        userManageService.resetPassword(id, dto.getNewPassword());
        return Result.ok();
    }

    /** 启用/禁用账号。 */
    @PutMapping("/{id}/status")
    @PreAuthorize("hasAuthority('user:manage')")
    public Result<Void> toggleStatus(@PathVariable Long id, @RequestParam Integer status) {
        userManageService.toggleStatus(id, status);
        return Result.ok();
    }

    /** 分配角色。 */
    @PutMapping("/{id}/roles")
    @PreAuthorize("hasAuthority('role:assign')")
    @OperationLog(module = "系统管理", operation = "分配角色")
    public Result<Void> assignRoles(@PathVariable Long id, @Valid @RequestBody AssignRoleDTO dto) {
        userManageService.assignRoles(id, dto.getRoleIds());
        return Result.ok();
    }
}
