package com.attendance.attendance_system.service.impl;

import com.attendance.attendance_system.common.PageResult;
import com.attendance.attendance_system.entity.SysOperationLog;
import com.attendance.attendance_system.mapper.SysOperationLogMapper;
import com.attendance.attendance_system.service.LogService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 操作日志服务实现。
 */
@Service
@RequiredArgsConstructor
public class LogServiceImpl implements LogService {

    private final SysOperationLogMapper logMapper;

    @Override
    public PageResult<SysOperationLog> list(long page, long size) {
        Page<SysOperationLog> result = logMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<SysOperationLog>().orderByDesc(SysOperationLog::getId));
        return PageResult.of(result.getRecords(), result.getTotal());
    }

    @Override
    public void clear() {
        logMapper.delete(new LambdaQueryWrapper<SysOperationLog>().isNotNull(SysOperationLog::getId));
    }
}
