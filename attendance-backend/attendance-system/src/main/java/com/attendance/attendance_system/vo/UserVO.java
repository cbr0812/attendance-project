package com.attendance.attendance_system.vo;

import lombok.Data;

import java.util.List;

/**
 * 用户信息视图对象（不含密码）。
 */
@Data
public class UserVO {

    private Long id;

    private String username;

    /** 角色编码列表，如 [ROLE_EMPLOYEE] */
    private List<String> roles;

    /** 权限码列表，如 [attendance:check] */
    private List<String> permissions;

    /** 账号状态 1启用 0禁用 */
    private Integer status;
}
