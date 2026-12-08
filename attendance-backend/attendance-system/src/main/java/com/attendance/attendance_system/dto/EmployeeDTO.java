package com.attendance.attendance_system.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDate;

/**
 * 管理员新增 / 修改员工时的请求体。
 */
@Data
public class EmployeeDTO {

    /** 关联用户表 user.id（可为空，表示暂不关联账号） */
    private Long userId;

    @NotBlank(message = "姓名不能为空")
    private String name;

    /** 0 未知 / 1 男 / 2 女 */
    private Integer gender;

    private String phone;

    private String email;

    private Long departmentId;

    private String position;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate hireDate;
}
