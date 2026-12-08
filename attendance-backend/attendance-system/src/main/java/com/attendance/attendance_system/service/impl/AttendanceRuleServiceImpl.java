package com.attendance.attendance_system.service.impl;

import com.attendance.attendance_system.common.BusinessException;
import com.attendance.attendance_system.dto.AttendanceRuleDTO;
import com.attendance.attendance_system.entity.AttendanceRule;
import com.attendance.attendance_system.mapper.AttendanceRuleMapper;
import com.attendance.attendance_system.service.AttendanceRuleService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * 考勤规则服务实现。
 */
@Service
public class AttendanceRuleServiceImpl extends ServiceImpl<AttendanceRuleMapper, AttendanceRule>
        implements AttendanceRuleService {

    @Override
    public AttendanceRule getActive() {
        AttendanceRule rule = getOne(new LambdaQueryWrapper<AttendanceRule>()
                .eq(AttendanceRule::getEnabled, 1)
                .orderByDesc(AttendanceRule::getId)
                .last("LIMIT 1"), false);
        if (rule == null) {
            throw new BusinessException(500, "考勤规则未配置");
        }
        return rule;
    }

    @Override
    public AttendanceRule updateRule(AttendanceRuleDTO dto) {
        AttendanceRule rule = getActive();
        rule.setName(dto.getName());
        rule.setCheckInTime(dto.getCheckInTime());
        rule.setCheckOutTime(dto.getCheckOutTime());
        rule.setLateGraceMinutes(dto.getLateGraceMinutes());
        rule.setEarlyLeaveMinutes(dto.getEarlyLeaveMinutes());
        rule.setOvertimeFactor(dto.getOvertimeFactor());
        rule.setAbsentMinutes(dto.getAbsentMinutes());
        rule.setEnabled(dto.getEnabled());
        updateById(rule);
        return rule;
    }
}
