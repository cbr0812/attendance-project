package com.attendance.attendance_system.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 数据字典项请求体。
 */
@Data
public class DictItemDTO {

    @NotNull(message = "字典类型不能为空")
    private Long typeId;

    @NotBlank(message = "标签不能为空")
    private String label;

    @NotBlank(message = "值不能为空")
    private String value;

    private Integer sort;

    private Integer enabled;
}
