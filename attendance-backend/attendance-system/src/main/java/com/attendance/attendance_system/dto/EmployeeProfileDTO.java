package com.attendance.attendance_system.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 员工更新自己个人信息时的请求体（仅限基础字段）。
 */
@Data
public class EmployeeProfileDTO {

    @NotBlank(message = "姓名不能为空")
    private String name;

    /** 0 未知 / 1 男 / 2 女 */
    private Integer gender;

    private String phone;

    private String email;
}
