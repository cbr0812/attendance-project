package com.attendance.attendance_system.service;

import com.attendance.attendance_system.common.PageResult;
import com.attendance.attendance_system.dto.EmployeeDTO;
import com.attendance.attendance_system.dto.EmployeeProfileDTO;
import com.attendance.attendance_system.entity.Employee;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 员工信息管理服务。
 */
public interface EmployeeService extends IService<Employee> {

    /** 根据当前登录用户解析员工（userId -> employee）。 */
    Employee getCurrentEmployee();

    /** 获取当前登录员工信息。 */
    Employee getMe();

    /**
     * 当前用户作为「部门主管」可管理的员工 ID 列表。
     * HR / 管理员返回 null（表示不限范围）。
     */
    List<Long> currentManagedEmployeeIds();

    /** 当前员工更新自己的信息。 */
    void updateMe(EmployeeProfileDTO dto);

    /** 当前员工录入人脸底图。 */
    void registerFace(String photo);

    /** 分页查询员工（HR/管理员看全部，部门主管自动限定本部门）。 */
    PageResult<Employee> listEmployees(long page, long size, Long departmentId, String keyword);

    /** 新增员工。 */
    Employee createEmployee(EmployeeDTO dto);

    /** 修改员工。 */
    void updateEmployee(Long id, EmployeeDTO dto);

    /** 删除员工。 */
    void deleteEmployee(Long id);
}
