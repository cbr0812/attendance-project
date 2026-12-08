package com.attendance.attendance_system.service;

import com.attendance.attendance_system.dto.AttendanceRuleDTO;
import com.attendance.attendance_system.entity.AttendanceRule;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 考勤规则服务。
 */
public interface AttendanceRuleService extends IService<AttendanceRule> {

    /** 获取当前生效的规则。 */
    AttendanceRule getActive();

    /** 更新当前生效规则。 */
    AttendanceRule updateRule(AttendanceRuleDTO dto);
}
