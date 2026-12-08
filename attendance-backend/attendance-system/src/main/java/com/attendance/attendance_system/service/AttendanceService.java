package com.attendance.attendance_system.service;

import com.attendance.attendance_system.dto.ClockInDTO;
import com.attendance.attendance_system.entity.ClockInRecord;
import com.attendance.attendance_system.vo.AttendanceSummaryVO;
import com.attendance.attendance_system.vo.DailyAttendanceVO;
import com.attendance.attendance_system.vo.EmployeeMonthReportVO;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 考勤打卡服务。
 */
public interface AttendanceService extends IService<ClockInRecord> {

    /** 员工打卡（上班/下班）。 */
    ClockInRecord check(ClockInDTO dto);

    /** 个人某月每日考勤记录。 */
    List<DailyAttendanceVO> myRecords(String month);

    /** 个人月考勤汇总。 */
    AttendanceSummaryVO mySummary(String month);

    /** 全员月考勤汇总（HR/管理员，可按部门筛选）。 */
    List<AttendanceSummaryVO> allSummary(String month, Long departmentId);

    /** 部门主管查看本部门月考勤汇总。 */
    List<AttendanceSummaryVO> deptSummary(String month);

    /** 单个员工考勤月报（汇总 + 每日明细，主管/HR 数据权限隔离）。 */
    EmployeeMonthReportVO employeeReport(Long employeeId, String month);
}
