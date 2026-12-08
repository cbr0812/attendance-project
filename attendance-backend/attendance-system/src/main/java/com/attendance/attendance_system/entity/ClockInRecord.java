package com.attendance.attendance_system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 打卡流水实体，对应表 clock_in_record。一次打卡一行（上班/下班分开记录）。
 */
@Data
@TableName("clock_in_record")
public class ClockInRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long employeeId;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate workDate;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime clockTime;

    /** 打卡类型：CHECK_IN / CHECK_OUT */
    private String clockType;

    /** 来源：FACE / FINGERPRINT / MANUAL */
    private String source;

    private String location;

    /** 打卡照片（base64） */
    @JsonIgnore
    private String photo;

    /** 即时校验状态：NORMAL / LATE / EARLY */
    private String verifyStatus;
}
