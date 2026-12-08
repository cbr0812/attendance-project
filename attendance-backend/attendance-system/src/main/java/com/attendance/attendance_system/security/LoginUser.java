package com.attendance.attendance_system.security;

import java.util.List;

/**
 * 当前登录用户信息（从 JWT 解析得到）。
 *
 * @param userId   用户 ID
 * @param username 登录账号
 * @param roles    角色编码列表（如 ROLE_EMPLOYEE）
 */
public record LoginUser(Long userId, String username, List<String> roles) {
}
