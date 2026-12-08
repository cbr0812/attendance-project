package com.attendance.attendance_system.mapper;

import com.attendance.attendance_system.vo.DeptAttendanceVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 报表统计 Mapper（自定义分组 SQL）。
 */
@Mapper
public interface StatisticsMapper {

    /** 按部门 × 月聚合考勤（出勤率 / 迟到 / 旷工）。 */
    @Select("SELECT d.name AS deptName, COUNT(*) AS totalDays, " +
            "SUM(CASE WHEN ad.status='出勤' THEN 1 ELSE 0 END) AS presentDays, " +
            "SUM(CASE WHEN ad.status='迟到' THEN 1 ELSE 0 END) AS lateDays, " +
            "SUM(CASE WHEN ad.status='旷工' THEN 1 ELSE 0 END) AS absentDays " +
            "FROM attendance_daily ad " +
            "JOIN employee e ON ad.employee_id = e.id " +
            "JOIN department d ON e.department_id = d.id " +
            "WHERE DATE_FORMAT(ad.work_date, '%Y-%m') = #{month} " +
            "GROUP BY d.id, d.name ORDER BY d.id")
    List<DeptAttendanceVO> deptRate(@Param("month") String month);

    /** 导出用的明细行（部门 / 姓名 / 日期 / 状态）。 */
    @Select("SELECT d.name AS deptName, e.name AS employeeName, " +
            "DATE_FORMAT(ad.work_date, '%Y-%m-%d') AS workDate, ad.status AS status " +
            "FROM attendance_daily ad " +
            "JOIN employee e ON ad.employee_id = e.id " +
            "JOIN department d ON e.department_id = d.id " +
            "WHERE DATE_FORMAT(ad.work_date, '%Y-%m') = #{month} " +
            "ORDER BY d.id, e.id, ad.work_date")
    List<Map<String, Object>> exportRows(@Param("month") String month);
}
