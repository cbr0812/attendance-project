package com.attendance.attendance_system.controller;

import com.attendance.attendance_system.common.PageResult;
import com.attendance.attendance_system.common.Result;
import com.attendance.attendance_system.entity.SysOperationLog;
import com.attendance.attendance_system.service.LogService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 操作日志接口（系统管理员）。
 */
@RestController
@RequestMapping("/api/log")
@RequiredArgsConstructor
public class LogController {

    private final LogService logService;

    /** 分页查询操作日志。 */
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('system:log')")
    public Result<PageResult<SysOperationLog>> list(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size) {
        return Result.ok(logService.list(page, size));
    }

    /** 清空日志。 */
    @DeleteMapping("/clear")
    @PreAuthorize("hasAuthority('system:log')")
    public Result<Void> clear() {
        logService.clear();
        return Result.ok();
    }
}
