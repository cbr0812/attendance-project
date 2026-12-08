package com.attendance.attendance_system.service.impl;

import com.attendance.attendance_system.common.BusinessException;
import com.attendance.attendance_system.dto.ShiftDTO;
import com.attendance.attendance_system.entity.ShiftSchedule;
import com.attendance.attendance_system.mapper.ShiftScheduleMapper;
import com.attendance.attendance_system.service.ShiftService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

/**
 * 排班服务实现。
 */
@Service
public class ShiftServiceImpl extends ServiceImpl<ShiftScheduleMapper, ShiftSchedule> implements ShiftService {

    @Override
    public List<ShiftSchedule> listByDate(LocalDate date) {
        return list(new LambdaQueryWrapper<ShiftSchedule>()
                .eq(ShiftSchedule::getWorkDate, date)
                .orderByAsc(ShiftSchedule::getEmployeeId));
    }

    @Override
    public ShiftSchedule create(ShiftDTO dto) {
        ShiftSchedule existing = getOne(new LambdaQueryWrapper<ShiftSchedule>()
                .eq(ShiftSchedule::getEmployeeId, dto.getEmployeeId())
                .eq(ShiftSchedule::getWorkDate, dto.getWorkDate()), false);
        if (existing != null) {
            existing.setShiftName(dto.getShiftName());
            existing.setStartTime(dto.getStartTime());
            existing.setEndTime(dto.getEndTime());
            updateById(existing);
            return existing;
        }
        ShiftSchedule shift = new ShiftSchedule();
        shift.setEmployeeId(dto.getEmployeeId());
        shift.setWorkDate(dto.getWorkDate());
        shift.setShiftName(dto.getShiftName() == null ? "早班" : dto.getShiftName());
        shift.setStartTime(dto.getStartTime());
        shift.setEndTime(dto.getEndTime());
        save(shift);
        return shift;
    }

    @Override
    public void delete(Long id) {
        if (!removeById(id)) {
            throw new BusinessException(404, "排班不存在");
        }
    }
}
