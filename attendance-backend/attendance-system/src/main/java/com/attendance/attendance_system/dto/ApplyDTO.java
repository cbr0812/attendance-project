package com.attendance.attendance_system.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 考勤异常申请请求体（请假/补卡/加班/调休）。
 */
@Data
public class ApplyDTO {

    /** 类型：LEAVE / MAKEUP / OVERTIME / COMP_TIME */
    @NotBlank(message = "申请类型不能为空")
    private String applyType;

    @NotNull(message = "开始时间不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;

    private String reason;
}
