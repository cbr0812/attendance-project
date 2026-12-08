package com.attendance.attendance_system.service;

import com.attendance.attendance_system.vo.DeptAttendanceVO;

import java.util.List;

/**
 * 报表服务。
 */
public interface ReportService {

    /** 部门月考勤统计（出勤率等）。 */
    List<DeptAttendanceVO> deptRate(String month);

    /** 导出某月考勤明细为 CSV。 */
    String exportCsv(String month);
}
