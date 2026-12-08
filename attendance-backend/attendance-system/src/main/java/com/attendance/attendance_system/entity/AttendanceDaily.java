package com.attendance.attendance_system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 每日考勤汇总实体，对应表 attendance_daily。由定时任务每晚计算写入。
 */
@Data
@TableName("attendance_daily")
public class AttendanceDaily {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long employeeId;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate workDate;

    /** 状态：出勤 / 迟到 / 早退 / 旷工 / 缺卡 */
    private String status;

    private Long checkInId;

    private Long checkOutId;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime computedAt;
}
