package com.attendance.attendance_system.controller;

import com.attendance.attendance_system.common.Result;
import com.attendance.attendance_system.dto.ApplyApproveDTO;
import com.attendance.attendance_system.dto.ApplyDTO;
import com.attendance.attendance_system.entity.AttendanceApply;
import com.attendance.attendance_system.service.ApplyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 考勤异常申请（请假/补卡/加班/调休）接口。
 */
@RestController
@RequestMapping("/api/apply")
@RequiredArgsConstructor
public class ApplyController {

    private final ApplyService applyService;

    /** 员工提交申请。 */
    @PostMapping
    @PreAuthorize("hasAnyAuthority('leave:apply','attendance:apply')")
    public Result<AttendanceApply> apply(@Valid @RequestBody ApplyDTO dto) {
        return Result.ok(applyService.apply(dto));
    }

    /** 查看我的申请列表。 */
    @GetMapping("/my")
    @PreAuthorize("hasAuthority('leave:view:own')")
    public Result<List<AttendanceApply>> my() {
        return Result.ok(applyService.myList());
    }

    /** 待审批列表（可按类型过滤）。 */
    @GetMapping("/pending")
    @PreAuthorize("hasAnyAuthority('leave:approve','attendance:exception:manage')")
    public Result<List<AttendanceApply>> pending(@RequestParam(required = false) String type) {
        return Result.ok(applyService.pendingList(type));
    }

    /** 审批（通过/驳回）。 */
    @PutMapping("/approve/{id}")
    @PreAuthorize("hasAnyAuthority('leave:approve','attendance:exception:manage')")
    public Result<AttendanceApply> approve(@PathVariable Long id, @Valid @RequestBody ApplyApproveDTO dto) {
        return Result.ok(applyService.approve(id, dto));
    }
}
