package com.attendance.attendance_system.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 审批申请请求体。
 */
@Data
public class ApplyApproveDTO {

    /** true=通过，false=驳回 */
    @NotNull(message = "审批结果不能为空")
    private Boolean approved;

    /** 审批意见（驳回时建议填写） */
    private String comment;
}
