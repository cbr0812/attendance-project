package com.attendance.attendance_system.service.impl;

import com.attendance.attendance_system.common.BusinessException;
import com.attendance.attendance_system.common.PageResult;
import com.attendance.attendance_system.dto.EmployeeDTO;
import com.attendance.attendance_system.dto.EmployeeProfileDTO;
import com.attendance.attendance_system.entity.Department;
import com.attendance.attendance_system.entity.Employee;
import com.attendance.attendance_system.mapper.DepartmentMapper;
import com.attendance.attendance_system.mapper.EmployeeMapper;
import com.attendance.attendance_system.security.UserContext;
import com.attendance.attendance_system.service.EmployeeService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 员工信息管理服务实现。
 */
@Service
@RequiredArgsConstructor
public class EmployeeServiceImpl extends ServiceImpl<EmployeeMapper, Employee> implements EmployeeService {

    private final DepartmentMapper departmentMapper;

    @Override
    public Employee getCurrentEmployee() {
        Long userId = UserContext.userId();
        if (userId == null) {
            throw new BusinessException(401, "未登录");
        }
        Employee employee = getOne(new LambdaQueryWrapper<Employee>()
                .eq(Employee::getUserId, userId), false);
        if (employee == null) {
            throw new BusinessException(404, "员工信息不存在");
        }
        return employee;
    }

    @Override
    public Employee getMe() {
        return getCurrentEmployee();
    }

    @Override
    public List<Long> currentManagedEmployeeIds() {
        // HR / 管理员：不限范围
        if (UserContext.hasAuthority("attendance:view:all")) {
            return null;
        }
        Employee me = getCurrentEmployee();
        List<Department> depts = departmentMapper.selectList(new LambdaQueryWrapper<Department>()
                .eq(Department::getManagerId, me.getId()));
        if (depts.isEmpty()) {
            return List.of();
        }
        List<Long> deptIds = depts.stream().map(Department::getId).toList();
        return list(new LambdaQueryWrapper<Employee>().in(Employee::getDepartmentId, deptIds))
                .stream().map(Employee::getId).toList();
    }

    @Override
    public void updateMe(EmployeeProfileDTO dto) {
        Employee current = getCurrentEmployee();
        Employee update = new Employee();
        update.setId(current.getId());
        update.setName(dto.getName());
        update.setGender(dto.getGender());
        update.setPhone(dto.getPhone());
        update.setEmail(dto.getEmail());
        updateById(update);
    }

    @Override
    public void registerFace(String photo) {
        if (!StringUtils.hasText(photo)) {
            throw new BusinessException(400, "人脸照片不能为空");
        }
        Employee current = getCurrentEmployee();
        Employee update = new Employee();
        update.setId(current.getId());
        update.setFacePhoto(photo);
        updateById(update);
    }

    @Override
    public PageResult<Employee> listEmployees(long page, long size, Long departmentId, String keyword) {
        LambdaQueryWrapper<Employee> wrapper = new LambdaQueryWrapper<Employee>()
                .eq(departmentId != null, Employee::getDepartmentId, departmentId)
                .like(StringUtils.hasText(keyword), Employee::getName, keyword)
                .orderByDesc(Employee::getId);
        // 部门主管自动限定本部门员工
        if (!UserContext.hasAuthority("employee:manage")) {
            List<Long> scope = currentManagedEmployeeIds();
            if (scope == null) {
                scope = List.of();
            }
            if (scope.isEmpty()) {
                return PageResult.of(List.of(), 0);
            }
            wrapper.in(Employee::getId, scope);
        }
        Page<Employee> result = page(new Page<>(page, size), wrapper);
        return PageResult.of(result.getRecords(), result.getTotal());
    }

    @Override
    public Employee createEmployee(EmployeeDTO dto) {
        Employee employee = new Employee();
        BeanUtils.copyProperties(dto, employee);
        save(employee);
        return employee;
    }

    @Override
    public void updateEmployee(Long id, EmployeeDTO dto) {
        Employee employee = new Employee();
        BeanUtils.copyProperties(dto, employee);
        employee.setId(id);
        if (!updateById(employee)) {
            throw new BusinessException(404, "员工不存在");
        }
    }

    @Override
    public void deleteEmployee(Long id) {
        if (!removeById(id)) {
            throw new BusinessException(404, "员工不存在");
        }
    }
}
