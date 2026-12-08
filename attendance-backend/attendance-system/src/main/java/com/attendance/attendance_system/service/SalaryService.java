package com.attendance.attendance_system.service;

import com.attendance.attendance_system.dto.SalaryDTO;
import com.attendance.attendance_system.entity.SalaryRecord;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 薪资服务。
 */
public interface SalaryService extends IService<SalaryRecord> {

    /** 个人薪资记录。 */
    List<SalaryRecord> myList(String month);

    /** 全部薪资记录（HR，可按部门筛选）。 */
    List<SalaryRecord> listAll(String month, Long departmentId);

    /** 新增/更新薪资（员工+月份唯一）。 */
    SalaryRecord create(SalaryDTO dto);

    /** 删除薪资记录。 */
    void delete(Long id);
}
