package com.attendance.attendance_system.vo;

import lombok.Data;

/**
 * 考勤汇总视图对象（个人或部门中某个员工）。
 */
@Data
public class AttendanceSummaryVO {

    private Long employeeId;

    private String employeeName;

    /** 出勤天数 */
    private Integer attendanceDays;

    /** 迟到次数 */
    private Integer lateCount;

    /** 早退次数 */
    private Integer earlyCount;

    /** 缺卡次数 */
    private Integer missingCount;

    /** 旷工次数 */
    private Integer absentCount;
}
