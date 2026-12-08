package com.attendance.attendance_system.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 考勤扣款记录请求体。
 */
@Data
public class SalaryDTO {

    @NotNull(message = "员工不能为空")
    private Long employeeId;

    @NotBlank(message = "考勤月份不能为空")
    private String month;

    /** 考勤扣款 */
    private BigDecimal deduction;

    /** 扣款原因 */
    private String remark;
}
