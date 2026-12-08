package com.attendance.attendance_system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 考勤异常申请实体，对应表 attendance_apply。统一承载请假/补卡/加班/调休。
 */
@Data
@TableName("attendance_apply")
public class AttendanceApply {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long employeeId;

    /** 类型：LEAVE / MAKEUP / OVERTIME / COMP_TIME */
    private String applyType;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;

    private String reason;

    /** 状态：PENDING / APPROVED / REJECTED */
    private String status;

    private Long approverId;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime approveTime;

    private String approveComment;

    /** 预留：工作流实例 ID */
    private String workflowId;
}
