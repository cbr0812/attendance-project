package com.attendance.attendance_system.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * 管理员分配角色请求体。
 */
@Data
public class AssignRoleDTO {

    @NotNull(message = "角色列表不能为空")
    private List<Long> roleIds;
}
