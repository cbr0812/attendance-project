package com.attendance.attendance_system.service;

import com.attendance.attendance_system.common.PageResult;
import com.attendance.attendance_system.entity.SysOperationLog;

/**
 * 操作日志服务。
 */
public interface LogService {

    PageResult<SysOperationLog> list(long page, long size);

    void clear();
}
