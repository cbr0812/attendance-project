package com.attendance.attendance_system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 角色实体，对应表 sys_role。
 */
@Data
@TableName("sys_role")
public class SysRole {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 角色编码，如 ROLE_EMPLOYEE */
    private String code;

    /** 角色名称 */
    private String name;

    /** 角色描述 */
    private String description;
}
