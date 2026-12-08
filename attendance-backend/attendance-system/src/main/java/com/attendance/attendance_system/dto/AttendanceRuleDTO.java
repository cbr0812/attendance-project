package com.attendance.attendance_system.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalTime;

/**
 * 考勤规则配置请求体。
 */
@Data
public class AttendanceRuleDTO {

    private String name;

    @NotNull(message = "上班时间不能为空")
    @JsonFormat(pattern = "HH:mm:ss")
    private LocalTime checkInTime;

    @NotNull(message = "下班时间不能为空")
    @JsonFormat(pattern = "HH:mm:ss")
    private LocalTime checkOutTime;

    private Integer lateGraceMinutes;

    private Integer earlyLeaveMinutes;

    private BigDecimal overtimeFactor;

    private Integer absentMinutes;

    private Integer enabled;
}
