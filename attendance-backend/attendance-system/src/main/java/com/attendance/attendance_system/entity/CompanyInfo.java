package com.attendance.attendance_system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 公司信息实体，对应表 company_info（单行）。
 */
@Data
@TableName("company_info")
public class CompanyInfo {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    private String shortName;

    private String address;

    private String phone;

    private String email;

    private String description;
}
