package com.attendance.attendance_system.service.impl;

import com.attendance.attendance_system.mapper.StatisticsMapper;
import com.attendance.attendance_system.service.ReportService;
import com.attendance.attendance_system.vo.DeptAttendanceVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 报表服务实现。
 */
@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {

    private final StatisticsMapper statisticsMapper;

    @Override
    public List<DeptAttendanceVO> deptRate(String month) {
        return statisticsMapper.deptRate(month);
    }

    @Override
    public String exportCsv(String month) {
        List<Map<String, Object>> rows = statisticsMapper.exportRows(month);
        StringBuilder sb = new StringBuilder();
        sb.append('﻿'); // BOM，便于 Excel 识别中文
        sb.append("部门,姓名,日期,考勤状态\n");
        for (Map<String, Object> row : rows) {
            sb.append(csv(row.get("deptName"))).append(',')
                    .append(csv(row.get("employeeName"))).append(',')
                    .append(csv(row.get("workDate"))).append(',')
                    .append(csv(row.get("status"))).append('\n');
        }
        return sb.toString();
    }

    private String csv(Object value) {
        if (value == null) {
            return "";
        }
        String s = String.valueOf(value);
        if (s.contains(",") || s.contains("\"") || s.contains("\n")) {
            return '"' + s.replace("\"", "\"\"") + '"';
        }
        return s;
    }
}
