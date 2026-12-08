package com.attendance.attendance_system.service.impl;

import com.attendance.attendance_system.common.BusinessException;
import com.attendance.attendance_system.dto.SalaryDTO;
import com.attendance.attendance_system.entity.Employee;
import com.attendance.attendance_system.entity.SalaryRecord;
import com.attendance.attendance_system.mapper.SalaryRecordMapper;
import com.attendance.attendance_system.service.EmployeeService;
import com.attendance.attendance_system.service.SalaryService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

/**
 * 考勤扣款服务实现。
 */
@Service
@RequiredArgsConstructor
public class SalaryServiceImpl extends ServiceImpl<SalaryRecordMapper, SalaryRecord> implements SalaryService {

    private final EmployeeService employeeService;

    @Override
    public List<SalaryRecord> myList(String month) {
        Long employeeId = employeeService.getCurrentEmployee().getId();
        return list(new LambdaQueryWrapper<SalaryRecord>()
                .eq(SalaryRecord::getEmployeeId, employeeId)
                .eq(month != null && !month.isBlank(), SalaryRecord::getMonth, month)
                .orderByDesc(SalaryRecord::getMonth));
    }

    @Override
    public List<SalaryRecord> listAll(String month, Long departmentId) {
        LambdaQueryWrapper<SalaryRecord> wrapper = new LambdaQueryWrapper<SalaryRecord>()
                .eq(month != null && !month.isBlank(), SalaryRecord::getMonth, month)
                .orderByAsc(SalaryRecord::getEmployeeId)
                .orderByDesc(SalaryRecord::getMonth);
        if (departmentId != null) {
            List<Long> ids = employeeService.list(new LambdaQueryWrapper<Employee>()
                            .eq(Employee::getDepartmentId, departmentId))
                    .stream().map(Employee::getId).toList();
            if (ids.isEmpty()) {
                return List.of();
            }
            wrapper.in(SalaryRecord::getEmployeeId, ids);
        }
        return list(wrapper);
    }

    @Override
    public SalaryRecord create(SalaryDTO dto) {
        BigDecimal deduction = dto.getDeduction() == null ? BigDecimal.ZERO : dto.getDeduction();

        SalaryRecord existing = getOne(new LambdaQueryWrapper<SalaryRecord>()
                .eq(SalaryRecord::getEmployeeId, dto.getEmployeeId())
                .eq(SalaryRecord::getMonth, dto.getMonth()), false);
        if (existing != null) {
            existing.setDeduction(deduction);
            existing.setRemark(dto.getRemark());
            updateById(existing);
            return existing;
        }
        SalaryRecord record = new SalaryRecord();
        record.setEmployeeId(dto.getEmployeeId());
        record.setMonth(dto.getMonth());
        record.setDeduction(deduction);
        record.setRemark(dto.getRemark());
        save(record);
        return record;
    }

    @Override
    public void delete(Long id) {
        if (!removeById(id)) {
            throw new BusinessException(404, "扣款记录不存在");
        }
    }
}
