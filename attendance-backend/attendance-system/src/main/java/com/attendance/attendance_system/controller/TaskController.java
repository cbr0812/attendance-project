package com.attendance.attendance_system.controller;

import com.attendance.attendance_system.common.Result;
import com.attendance.attendance_system.task.AttendanceScheduler;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

/**
 * 系统任务接口（手动触发考勤日结）。
 */
@RestController
@RequestMapping("/api/task")
@RequiredArgsConstructor
public class TaskController {

    private final AttendanceScheduler scheduler;

    /** 手动触发某日考勤日结（默认昨天），HR/管理员可操作。 */
    @PostMapping("/recompute")
    @PreAuthorize("hasAuthority('attendance:view:all')")
    public Result<Integer> recompute(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date) {
        LocalDate target = date == null ? LocalDate.now().minusDays(1) : date;
        return Result.ok(scheduler.computeFor(target));
    }
}
