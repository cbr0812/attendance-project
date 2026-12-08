package com.attendance.attendance_system.vo;

import lombok.Data;

/**
 * 部门考勤统计视图对象（用于 ECharts 报表）。
 */
@Data
public class DeptAttendanceVO {

    private String deptName;

    /** 排班总天数 */
    private Long totalDays;

    /** 出勤天数 */
    private Long presentDays;

    /** 迟到天数 */
    private Long lateDays;

    /** 旷工天数 */
    private Long absentDays;

    /** 出勤率（百分比，0-100） */
    public Double getAttendanceRate() {
        if (totalDays == null || totalDays == 0) {
            return 0.0;
        }
        return Math.round((presentDays == null ? 0 : presentDays) * 1000.0 / totalDays) / 10.0;
    }
}
