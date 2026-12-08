package com.attendance.attendance_system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.time.LocalDate;

/**
 * 员工信息实体，对应表 employee。
 */
@Data
@TableName("employee")
public class Employee {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 关联用户表 user.id */
    private Long userId;

    private String name;

    /** 0 未知 / 1 男 / 2 女 */
    private Integer gender;

    private String phone;

    private String email;

    /** 人脸底图（base64），用于人脸打卡 1:1 比对 */
    @JsonIgnore
    private String facePhoto;

    private Long departmentId;

    private String position;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate hireDate;
}
