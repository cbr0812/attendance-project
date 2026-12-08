package com.attendance.attendance_system.controller;

import com.attendance.attendance_system.common.Result;
import com.attendance.attendance_system.service.ReportService;
import com.attendance.attendance_system.vo.DeptAttendanceVO;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * 报表接口。
 */
@RestController
@RequestMapping("/api/report")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    /** 部门月考勤统计（出勤率，供 ECharts）。 */
    @GetMapping("/dept-rate")
    @PreAuthorize("hasAnyAuthority('attendance:view:all','attendance:view:dept')")
    public Result<List<DeptAttendanceVO>> deptRate(@RequestParam String month) {
        return Result.ok(reportService.deptRate(month));
    }

    /** 导出某月考勤明细 CSV。 */
    @GetMapping("/export")
    @PreAuthorize("hasAuthority('report:export')")
    public ResponseEntity<byte[]> export(@RequestParam String month) {
        String csv = reportService.exportCsv(month);
        byte[] bytes = csv.getBytes(StandardCharsets.UTF_8);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(new MediaType("text", "csv", StandardCharsets.UTF_8));
        headers.setContentDispositionFormData("attachment", "attendance-" + month + ".csv");
        return new ResponseEntity<>(bytes, headers, HttpStatus.OK);
    }
}
