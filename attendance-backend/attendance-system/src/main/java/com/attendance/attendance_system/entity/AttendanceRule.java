package com.attendance.attendance_system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalTime;

/**
 * 考勤规则实体，对应表 attendance_rule。
 */
@Data
@TableName("attendance_rule")
public class AttendanceRule {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    @JsonFormat(pattern = "HH:mm:ss")
    private LocalTime checkInTime;

    @JsonFormat(pattern = "HH:mm:ss")
    private LocalTime checkOutTime;

    /** 迟到宽限分钟数 */
    private Integer lateGraceMinutes;

    /** 早退宽限分钟数 */
    private Integer earlyLeaveMinutes;

    /** 加班工资系数 */
    private BigDecimal overtimeFactor;

    /** 旷工判定：迟到超过 N 分钟即旷工 */
    private Integer absentMinutes;

    /** 是否启用 1启用 0停用 */
    private Integer enabled;
}
