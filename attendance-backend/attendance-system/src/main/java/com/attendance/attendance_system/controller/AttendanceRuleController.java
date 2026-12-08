package com.attendance.attendance_system.controller;

import com.attendance.attendance_system.common.OperationLog;
import com.attendance.attendance_system.common.Result;
import com.attendance.attendance_system.dto.AttendanceRuleDTO;
import com.attendance.attendance_system.entity.AttendanceRule;
import com.attendance.attendance_system.service.AttendanceRuleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 考勤规则接口。
 */
@RestController
@RequestMapping("/api/rule")
@RequiredArgsConstructor
public class AttendanceRuleController {

    private final AttendanceRuleService ruleService;

    /** 查看当前生效规则。 */
    @GetMapping
    @PreAuthorize("hasAnyAuthority('attendance:rule:manage','attendance:check')")
    public Result<AttendanceRule> get() {
        return Result.ok(ruleService.getActive());
    }

    /** 配置考勤规则（HR）。 */
    @PutMapping
    @PreAuthorize("hasAuthority('attendance:rule:manage')")
    @OperationLog(module = "考勤规则", operation = "配置考勤规则")
    public Result<AttendanceRule> update(@Valid @RequestBody AttendanceRuleDTO dto) {
        return Result.ok(ruleService.updateRule(dto));
    }
}
