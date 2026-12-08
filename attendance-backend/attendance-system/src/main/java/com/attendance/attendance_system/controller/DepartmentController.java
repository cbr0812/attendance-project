package com.attendance.attendance_system.controller;

import com.attendance.attendance_system.common.OperationLog;
import com.attendance.attendance_system.common.Result;
import com.attendance.attendance_system.dto.DepartmentDTO;
import com.attendance.attendance_system.entity.Department;
import com.attendance.attendance_system.service.DepartmentService;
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
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 部门管理接口。
 */
@RestController
@RequestMapping("/api/department")
@RequiredArgsConstructor
public class DepartmentController {

    private final DepartmentService departmentService;

    /** 新增部门。 */
    @PostMapping
    @PreAuthorize("hasAuthority('department:manage')")
    @OperationLog(module = "部门管理", operation = "新增部门")
    public Result<Department> create(@Valid @RequestBody DepartmentDTO dto) {
        return Result.ok(departmentService.create(dto));
    }

    /** 部门列表（登录即可，用于下拉等）。 */
    @GetMapping("/list")
    public Result<List<Department>> list() {
        return Result.ok(departmentService.listAll());
    }

    /** 修改部门。 */
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('department:manage')")
    @OperationLog(module = "部门管理", operation = "修改部门")
    public Result<Department> update(@PathVariable Long id, @Valid @RequestBody DepartmentDTO dto) {
        return Result.ok(departmentService.update(id, dto));
    }

    /** 删除部门。 */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('department:manage')")
    @OperationLog(module = "部门管理", operation = "删除部门")
    public Result<Void> delete(@PathVariable Long id) {
        departmentService.delete(id);
        return Result.ok();
    }
}
