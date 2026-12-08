package com.attendance.attendance_system.service;

import com.attendance.attendance_system.dto.ShiftDTO;
import com.attendance.attendance_system.entity.ShiftSchedule;
import com.baomidou.mybatisplus.extension.service.IService;

import java.time.LocalDate;
import java.util.List;

/**
 * 排班服务。
 */
public interface ShiftService extends IService<ShiftSchedule> {

    /** 查询某日排班。 */
    List<ShiftSchedule> listByDate(LocalDate date);

    /** 新增/更新排班（同日重复则更新）。 */
    ShiftSchedule create(ShiftDTO dto);

    /** 删除排班。 */
    void delete(Long id);
}
