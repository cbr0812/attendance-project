package com.attendance.attendance_system.vo;

import lombok.Data;

/**
 * 登录成功结果：token + 用户信息。
 */
@Data
public class LoginResultVO {

    private String token;

    private UserVO user;
}
