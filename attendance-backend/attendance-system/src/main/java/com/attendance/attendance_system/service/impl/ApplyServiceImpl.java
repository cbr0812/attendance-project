package com.attendance.attendance_system.service.impl;

import com.attendance.attendance_system.common.BusinessException;
import com.attendance.attendance_system.common.LeaveStatus;
import com.attendance.attendance_system.dto.ApplyApproveDTO;
import com.attendance.attendance_system.dto.ApplyDTO;
import com.attendance.attendance_system.entity.AttendanceApply;
import com.attendance.attendance_system.entity.Employee;
import com.attendance.attendance_system.mapper.AttendanceApplyMapper;
import com.attendance.attendance_system.security.UserContext;
import com.attendance.attendance_system.service.ApplyService;
import com.attendance.attendance_system.service.EmployeeService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 考勤异常申请服务实现。
 * 审批范围：部门主管审批本部门；HR 跨部门审批补卡/加班/调休。
 */
@Service
@RequiredArgsConstructor
public class ApplyServiceImpl extends ServiceImpl<AttendanceApplyMapper, AttendanceApply>
        implements ApplyService {

    private static final String LEAVE = "LEAVE";

    private final EmployeeService employeeService;

    @Override
    public AttendanceApply apply(ApplyDTO dto) {
        Employee employee = employeeService.getCurrentEmployee();
        if (!LEAVE.equals(dto.getApplyType()) && dto.getStartTime() == null) {
            throw new BusinessException(400, "开始时间不能为空");
        }
        if (dto.getEndTime() != null && dto.getStartTime() != null
                && dto.getStartTime().isAfter(dto.getEndTime())) {
            throw new BusinessException(400, "结束时间不能早于开始时间");
        }
        AttendanceApply apply = new AttendanceApply();
        apply.setEmployeeId(employee.getId());
        apply.setApplyType(dto.getApplyType());
        apply.setStartTime(dto.getStartTime());
        apply.setEndTime(dto.getEndTime());
        apply.setReason(dto.getReason());
        apply.setStatus(LeaveStatus.PENDING);
        save(apply);
        return apply;
    }

    @Override
    public List<AttendanceApply> myList() {
        Long employeeId = employeeService.getCurrentEmployee().getId();
        return list(new LambdaQueryWrapper<AttendanceApply>()
                .eq(AttendanceApply::getEmployeeId, employeeId)
                .orderByDesc(AttendanceApply::getId));
    }

    @Override
    public List<AttendanceApply> pendingList(String applyType) {
        List<String> allowed = allowedApproveTypes();
        if (allowed.isEmpty()) {
            throw new BusinessException(403, "无权限审批");
        }
        List<Long> scope = employeeService.currentManagedEmployeeIds();
        LambdaQueryWrapper<AttendanceApply> wrapper = new LambdaQueryWrapper<AttendanceApply>()
                .eq(AttendanceApply::getStatus, LeaveStatus.PENDING)
                .in(AttendanceApply::getApplyType, allowed)
                .eq(applyType != null && !applyType.isBlank(), AttendanceApply::getApplyType, applyType)
                .orderByAsc(AttendanceApply::getId);
        if (scope != null) {
            if (scope.isEmpty()) {
                return List.of();
            }
            wrapper.in(AttendanceApply::getEmployeeId, scope);
        }
        return list(wrapper);
    }

    @Override
    public AttendanceApply approve(Long id, ApplyApproveDTO dto) {
        AttendanceApply apply = getById(id);
        if (apply == null) {
            throw new BusinessException(404, "申请不存在");
        }
        if (!LeaveStatus.PENDING.equals(apply.getStatus())) {
            throw new BusinessException(400, "该申请已审批，不能重复操作");
        }
        if (!canApproveType(apply.getApplyType())) {
            throw new BusinessException(403, "无权限审批该类型申请");
        }
        List<Long> scope = employeeService.currentManagedEmployeeIds();
        if (scope != null && !scope.contains(apply.getEmployeeId())) {
            throw new BusinessException(403, "无权限审批该员工的申请（非本部门）");
        }

        Employee approver = employeeService.getCurrentEmployee();
        if (approver.getId().equals(apply.getEmployeeId())) {
            throw new BusinessException(400, "不能审批自己的申请");
        }

        apply.setStatus(Boolean.TRUE.equals(dto.getApproved()) ? LeaveStatus.APPROVED : LeaveStatus.REJECTED);
        apply.setApproverId(approver.getId());
        apply.setApproveTime(LocalDateTime.now());
        apply.setApproveComment(dto.getComment());
        updateById(apply);
        return apply;
    }

    private boolean canApproveType(String type) {
        if (LEAVE.equals(type)) {
            return UserContext.hasAuthority("leave:approve");
        }
        return UserContext.hasAuthority("attendance:exception:manage");
    }

    private List<String> allowedApproveTypes() {
        List<String> types = new ArrayList<>();
        if (UserContext.hasAuthority("leave:approve")) {
            types.add(LEAVE);
        }
        if (UserContext.hasAuthority("attendance:exception:manage")) {
            types.add("MAKEUP");
            types.add("OVERTIME");
            types.add("COMP_TIME");
        }
        return types;
    }
}
