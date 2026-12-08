package com.attendance.attendance_system.controller;

import com.attendance.attendance_system.common.OperationLog;
import com.attendance.attendance_system.common.PageResult;
import com.attendance.attendance_system.common.Result;
import com.attendance.attendance_system.dto.EmployeeDTO;
import com.attendance.attendance_system.dto.EmployeeProfileDTO;
import com.attendance.attendance_system.dto.FaceRegisterDTO;
import com.attendance.attendance_system.entity.Employee;
import com.attendance.attendance_system.service.EmployeeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 员工信息管理接口。
 */
@RestController
@RequestMapping("/api/employee")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;

    /** 获取当前登录员工信息。 */
    @GetMapping("/me")
    @PreAuthorize("hasAuthority('employee:view:own')")
    public Result<Employee> me() {
        return Result.ok(employeeService.getMe());
    }

    /** 当前员工更新自己的信息。 */
    @PutMapping("/me")
    @PreAuthorize("hasAuthority('employee:update:own')")
    public Result<Void> updateMe(@Valid @RequestBody EmployeeProfileDTO dto) {
        employeeService.updateMe(dto);
        return Result.ok();
    }

    /** 当前员工录入人脸底图。 */
    @PostMapping("/me/face")
    @PreAuthorize("hasAuthority('employee:update:own')")
    public Result<Void> registerFace(@Valid @RequestBody FaceRegisterDTO dto) {
        employeeService.registerFace(dto.getPhoto());
        return Result.ok();
    }

    /** 分页查询员工（HR/管理员看全部，部门主管自动限定本部门）。 */
    @GetMapping("/list")
    @PreAuthorize("hasAnyAuthority('employee:manage','employee:view:dept')")
    public Result<PageResult<Employee>> list(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) String keyword) {
        return Result.ok(employeeService.listEmployees(page, size, departmentId, keyword));
    }

    /** 新增员工。 */
    @PostMapping
    @PreAuthorize("hasAuthority('employee:manage')")
    @OperationLog(module = "员工管理", operation = "新增员工")
    public Result<Employee> create(@Valid @RequestBody EmployeeDTO dto) {
        return Result.ok(employeeService.createEmployee(dto));
    }

    /** 修改员工。 */
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('employee:manage')")
    @OperationLog(module = "员工管理", operation = "修改员工")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody EmployeeDTO dto) {
        employeeService.updateEmployee(id, dto);
        return Result.ok();
    }

    /** 删除员工。 */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('employee:manage')")
    @OperationLog(module = "员工管理", operation = "删除员工")
    public Result<Void> delete(@PathVariable Long id) {
        employeeService.deleteEmployee(id);
        return Result.ok();
    }
}
