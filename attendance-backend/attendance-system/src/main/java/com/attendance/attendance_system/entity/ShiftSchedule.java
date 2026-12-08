package com.attendance.attendance_system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * 排班实体，对应表 shift_schedule。
 */
@Data
@TableName("shift_schedule")
public class ShiftSchedule {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long employeeId;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate workDate;

    /** 班次：早班 / 晚班 / 休息 */
    private String shiftName;

    @JsonFormat(pattern = "HH:mm:ss")
    private LocalTime startTime;

    @JsonFormat(pattern = "HH:mm:ss")
    private LocalTime endTime;
}
