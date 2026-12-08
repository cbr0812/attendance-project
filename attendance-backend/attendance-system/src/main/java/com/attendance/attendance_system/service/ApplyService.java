package com.attendance.attendance_system.service;

import com.attendance.attendance_system.dto.ApplyApproveDTO;
import com.attendance.attendance_system.dto.ApplyDTO;
import com.attendance.attendance_system.entity.AttendanceApply;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 考勤异常申请（请假/补卡/加班/调休）服务。
 */
public interface ApplyService extends IService<AttendanceApply> {

    /** 员工提交申请。 */
    AttendanceApply apply(ApplyDTO dto);

    /** 查看当前员工的申请列表。 */
    List<AttendanceApply> myList();

    /** 查看待审批列表（可按类型过滤）。 */
    List<AttendanceApply> pendingList(String applyType);

    /** 审批（通过/驳回）。 */
    AttendanceApply approve(Long id, ApplyApproveDTO dto);
}
