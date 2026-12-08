package com.attendance.attendance_system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 考勤扣款记录实体，对应表 salary_record。
 */
@Data
@TableName("salary_record")
public class SalaryRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long employeeId;

    /** 考勤月份 yyyy-MM */
    private String month;

    /** 考勤扣款 */
    private BigDecimal deduction;

    /** 扣款原因 */
    private String remark;
}
