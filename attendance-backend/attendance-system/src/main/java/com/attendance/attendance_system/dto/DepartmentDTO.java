package com.attendance.attendance_system.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 部门新增/修改请求体。
 */
@Data
public class DepartmentDTO {

    @NotBlank(message = "部门名称不能为空")
    private String name;

    /** 主管员工ID（可为空） */
    private Long managerId;
}
