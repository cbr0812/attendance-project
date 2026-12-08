package com.attendance.attendance_system.controller;

import com.attendance.attendance_system.common.OperationLog;
import com.attendance.attendance_system.common.Result;
import com.attendance.attendance_system.dto.SalaryDTO;
import com.attendance.attendance_system.entity.SalaryRecord;
import com.attendance.attendance_system.service.SalaryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 薪资条接口。
 */
@RestController
@RequestMapping("/api/salary")
@RequiredArgsConstructor
public class SalaryController {

    private final SalaryService salaryService;

    /** 个人薪资条。 */
    @GetMapping("/my")
    @PreAuthorize("hasAuthority('salary:view:own')")
    public Result<List<SalaryRecord>> my(@RequestParam(required = false) String month) {
        return Result.ok(salaryService.myList(month));
    }

    /** 全部薪资（HR，可按部门筛选）。 */
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('salary:manage')")
    public Result<List<SalaryRecord>> list(
            @RequestParam(required = false) String month,
            @RequestParam(required = false) Long departmentId) {
        return Result.ok(salaryService.listAll(month, departmentId));
    }

    /** 新增/更新薪资。 */
    @PostMapping
    @PreAuthorize("hasAuthority('salary:manage')")
    @OperationLog(module = "薪资", operation = "新增/更新薪资记录")
    public Result<SalaryRecord> create(@Valid @RequestBody SalaryDTO dto) {
        return Result.ok(salaryService.create(dto));
    }

    /** 删除薪资。 */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('salary:manage')")
    @OperationLog(module = "薪资", operation = "删除薪资记录")
    public Result<Void> delete(@PathVariable Long id) {
        salaryService.delete(id);
        return Result.ok();
    }
}
