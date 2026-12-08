package com.attendance.attendance_system.service.impl;

import com.attendance.attendance_system.common.BusinessException;
import com.attendance.attendance_system.dto.DepartmentDTO;
import com.attendance.attendance_system.entity.Department;
import com.attendance.attendance_system.mapper.DepartmentMapper;
import com.attendance.attendance_system.service.DepartmentService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 部门管理服务实现。
 */
@Service
public class DepartmentServiceImpl extends ServiceImpl<DepartmentMapper, Department> implements DepartmentService {

    @Override
    public Department create(DepartmentDTO dto) {
        Long count = count(new LambdaQueryWrapper<Department>()
                .eq(Department::getName, dto.getName()));
        if (count > 0) {
            throw new BusinessException(400, "部门名称已存在");
        }
        Department department = new Department();
        department.setName(dto.getName());
        department.setManagerId(dto.getManagerId());
        save(department);
        return department;
    }

    @Override
    public List<Department> listAll() {
        return list(new LambdaQueryWrapper<Department>().orderByAsc(Department::getId));
    }

    @Override
    public Department update(Long id, DepartmentDTO dto) {
        Department department = getById(id);
        if (department == null) {
            throw new BusinessException(404, "部门不存在");
        }
        department.setName(dto.getName());
        department.setManagerId(dto.getManagerId());
        updateById(department);
        return department;
    }

    @Override
    public void delete(Long id) {
        if (!removeById(id)) {
            throw new BusinessException(404, "部门不存在");
        }
    }
}
