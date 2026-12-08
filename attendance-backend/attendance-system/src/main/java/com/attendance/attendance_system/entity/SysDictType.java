package com.attendance.attendance_system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 数据字典类型实体，对应表 sys_dict_type。
 */
@Data
@TableName("sys_dict_type")
public class SysDictType {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 类型编码，如 LEAVE_TYPE */
    private String code;

    private String name;

    private String remark;
}
