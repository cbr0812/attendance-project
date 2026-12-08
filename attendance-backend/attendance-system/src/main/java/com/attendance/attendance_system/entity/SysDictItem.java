package com.attendance.attendance_system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 数据字典项实体，对应表 sys_dict_item。
 */
@Data
@TableName("sys_dict_item")
public class SysDictItem {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long typeId;

    /** 显示标签 */
    private String label;

    /** 值 */
    private String value;

    private Integer sort;

    /** 1 启用 / 0 停用 */
    private Integer enabled;
}
