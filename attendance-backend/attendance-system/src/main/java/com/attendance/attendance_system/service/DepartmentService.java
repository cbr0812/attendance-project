package com.attendance.attendance_system.service;

import com.attendance.attendance_system.dto.DepartmentDTO;
import com.attendance.attendance_system.entity.Department;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 部门管理服务。
 */
public interface DepartmentService extends IService<Department> {

    Department create(DepartmentDTO dto);

    List<Department> listAll();

    Department update(Long id, DepartmentDTO dto);

    void delete(Long id);
}
