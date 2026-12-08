package com.attendance.attendance_system.vo;

import lombok.Data;

import java.util.List;

/**
 * 单个员工考勤月报视图对象（汇总 + 每日明细）。
 */
@Data
public class EmployeeMonthReportVO {

    private String employeeName;

    private AttendanceSummaryVO summary;

    private List<DailyAttendanceVO> records;
}
