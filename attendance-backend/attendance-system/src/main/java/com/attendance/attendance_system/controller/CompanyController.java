package com.attendance.attendance_system.controller;

import com.attendance.attendance_system.common.OperationLog;
import com.attendance.attendance_system.common.Result;
import com.attendance.attendance_system.dto.CompanyInfoDTO;
import com.attendance.attendance_system.entity.CompanyInfo;
import com.attendance.attendance_system.service.CompanyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 公司信息接口。
 */
@RestController
@RequestMapping("/api/company")
@RequiredArgsConstructor
public class CompanyController {

    private final CompanyService companyService;

    /** 查询公司信息（登录即可）。 */
    @GetMapping
    public Result<CompanyInfo> get() {
        return Result.ok(companyService.get());
    }

    /** 更新公司信息（系统管理员）。 */
    @PutMapping
    @PreAuthorize("hasAuthority('company:manage')")
    @OperationLog(module = "公司信息", operation = "更新公司信息")
    public Result<CompanyInfo> update(@Valid @RequestBody CompanyInfoDTO dto) {
        return Result.ok(companyService.update(dto));
    }
}
