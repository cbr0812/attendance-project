package com.attendance.attendance_system.controller;

import com.attendance.attendance_system.common.Result;
import com.attendance.attendance_system.dto.ClockInDTO;
import com.attendance.attendance_system.entity.ClockInRecord;
import com.attendance.attendance_system.service.AttendanceService;
import com.attendance.attendance_system.vo.AttendanceSummaryVO;
import com.attendance.attendance_system.vo.DailyAttendanceVO;
import com.attendance.attendance_system.vo.EmployeeMonthReportVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 考勤打卡与查询接口。
 */
@RestController
@RequestMapping("/api/attendance")
@RequiredArgsConstructor
public class AttendanceController {

    private final AttendanceService attendanceService;

    /** 员工打卡（上班/下班）。 */
    @PostMapping("/check")
    @PreAuthorize("hasAuthority('attendance:check')")
    public Result<ClockInRecord> check(@Valid @RequestBody ClockInDTO dto) {
        return Result.ok(attendanceService.check(dto));
    }

    /** 个人某月每日考勤记录。 */
    @GetMapping("/my-records")
    @PreAuthorize("hasAuthority('attendance:view:own')")
    public Result<List<DailyAttendanceVO>> myRecords(@RequestParam String month) {
        return Result.ok(attendanceService.myRecords(month));
    }

    /** 个人月考勤汇总。 */
    @GetMapping("/summary")
    @PreAuthorize("hasAuthority('attendance:view:own')")
    public Result<AttendanceSummaryVO> summary(@RequestParam String month) {
        return Result.ok(attendanceService.mySummary(month));
    }

    /** 全员月考勤汇总（HR/管理员）。 */
    @GetMapping("/all")
    @PreAuthorize("hasAuthority('attendance:view:all')")
    public Result<List<AttendanceSummaryVO>> all(
            @RequestParam String month,
            @RequestParam(required = false) Long departmentId) {
        return Result.ok(attendanceService.allSummary(month, departmentId));
    }

    /** 本部门月考勤汇总（部门主管）。 */
    @GetMapping("/dept")
    @PreAuthorize("hasAuthority('attendance:view:dept')")
    public Result<List<AttendanceSummaryVO>> dept(@RequestParam String month) {
        return Result.ok(attendanceService.deptSummary(month));
    }

    /** 单个员工考勤月报（主管/HR，数据权限隔离）。 */
    @GetMapping("/report")
    @PreAuthorize("hasAnyAuthority('attendance:view:all','attendance:view:dept')")
    public Result<EmployeeMonthReportVO> report(
            @RequestParam Long employeeId,
            @RequestParam String month) {
        return Result.ok(attendanceService.employeeReport(employeeId, month));
    }
}
