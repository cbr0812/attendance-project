package com.attendance.attendance_system.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 数据字典类型请求体。
 */
@Data
public class DictTypeDTO {

    @NotBlank(message = "类型编码不能为空")
    private String code;

    @NotBlank(message = "类型名称不能为空")
    private String name;

    private String remark;
}
