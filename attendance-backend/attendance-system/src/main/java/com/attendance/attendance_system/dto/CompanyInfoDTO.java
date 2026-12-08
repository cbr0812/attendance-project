package com.attendance.attendance_system.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 公司信息请求体。
 */
@Data
public class CompanyInfoDTO {

    @NotBlank(message = "公司名称不能为空")
    private String name;

    private String shortName;

    private String address;

    private String phone;

    private String email;

    private String description;
}
