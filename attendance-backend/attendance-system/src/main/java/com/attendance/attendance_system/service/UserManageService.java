package com.attendance.attendance_system.service;

import com.attendance.attendance_system.vo.UserVO;

import java.util.List;

/**
 * 系统管理服务（账号/角色）。
 */
public interface UserManageService {

    /** 查询所有用户（含角色与权限）。 */
    List<UserVO> listUsers();

    /** 重置密码。 */
    void resetPassword(Long userId, String newPassword);

    /** 启用/禁用账号。 */
    void toggleStatus(Long userId, Integer status);

    /** 分配角色。 */
    void assignRoles(Long userId, List<Long> roleIds);
}
