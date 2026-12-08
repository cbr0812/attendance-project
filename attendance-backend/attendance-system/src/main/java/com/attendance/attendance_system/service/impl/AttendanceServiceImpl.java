package com.attendance.attendance_system.service.impl;

import com.attendance.attendance_system.common.BusinessException;
import com.attendance.attendance_system.dto.ClockInDTO;
import com.attendance.attendance_system.entity.AttendanceRule;
import com.attendance.attendance_system.entity.ClockInRecord;
import com.attendance.attendance_system.entity.Employee;
import com.attendance.attendance_system.mapper.AttendanceRuleMapper;
import com.attendance.attendance_system.mapper.ClockInRecordMapper;
import com.attendance.attendance_system.service.AttendanceCalculator;
import com.attendance.attendance_system.service.AttendanceService;
import com.attendance.attendance_system.service.EmployeeService;
import com.attendance.attendance_system.service.FaceRecognitionService;
import com.attendance.attendance_system.security.UserContext;
import com.attendance.attendance_system.vo.AttendanceSummaryVO;
import com.attendance.attendance_system.vo.DailyAttendanceVO;
import com.attendance.attendance_system.vo.EmployeeMonthReportVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 考勤打卡服务实现：打卡写入 clock_in_record，查询时按规则实时计算每日状态。
 */
@Service
@RequiredArgsConstructor
public class AttendanceServiceImpl extends ServiceImpl<ClockInRecordMapper, ClockInRecord>
        implements AttendanceService {

    private static final DateTimeFormatter MONTH_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM");
    private static final String CHECK_IN = "CHECK_IN";
    private static final String CHECK_OUT = "CHECK_OUT";

    private final EmployeeService employeeService;
    private final AttendanceRuleMapper ruleMapper;
    private final FaceRecognitionService faceRecognitionService;
    private final AttendanceCalculator calculator;

    @Override
    public ClockInRecord check(ClockInDTO dto) {
        Employee employee = employeeService.getCurrentEmployee();
        String clockType = dto.getClockType();
        if (!CHECK_IN.equals(clockType) && !CHECK_OUT.equals(clockType)) {
            throw new BusinessException(400, "打卡类型错误");
        }
        String location = buildLocation(dto);
        if (!StringUtils.hasText(location)) {
            throw new BusinessException(400, "缺少位置信息，无法打卡");
        }

        String source = "MANUAL";
        String photo = null;
        if (StringUtils.hasText(dto.getPhoto())) {
            if (!StringUtils.hasText(employee.getFacePhoto())) {
                throw new BusinessException(400, "尚未录入人脸底图，请先录入");
            }
            if (!faceRecognitionService.match(dto.getPhoto(), employee.getFacePhoto())) {
                throw new BusinessException(403, "人脸识别未通过，打卡失败");
            }
            source = "FACE";
            photo = dto.getPhoto();
        }

        LocalDate today = LocalDate.now();
        Long dup = count(new LambdaQueryWrapper<ClockInRecord>()
                .eq(ClockInRecord::getEmployeeId, employee.getId())
                .eq(ClockInRecord::getWorkDate, today)
                .eq(ClockInRecord::getClockType, clockType));
        if (dup != null && dup > 0) {
            throw new BusinessException(400, CHECK_IN.equals(clockType) ? "今日已打上班卡" : "今日已打下班卡");
        }

        LocalDateTime now = LocalDateTime.now();
        AttendanceRule rule = activeRule();
        ClockInRecord record = new ClockInRecord();
        record.setEmployeeId(employee.getId());
        record.setWorkDate(today);
        record.setClockTime(now);
        record.setClockType(clockType);
        record.setSource(source);
        record.setLocation(location);
        record.setPhoto(photo);
        record.setVerifyStatus(calculator.verifyStatus(rule, clockType, now));
        save(record);
        return record;
    }

    @Override
    public List<DailyAttendanceVO> myRecords(String month) {
        Employee employee = employeeService.getCurrentEmployee();
        YearMonth ym = parseMonth(month);
        List<ClockInRecord> records = list(new LambdaQueryWrapper<ClockInRecord>()
                .eq(ClockInRecord::getEmployeeId, employee.getId())
                .between(ClockInRecord::getWorkDate, ym.atDay(1), ym.atEndOfMonth())
                .orderByAsc(ClockInRecord::getClockTime));
        return toDaily(activeRule(), records);
    }

    @Override
    public AttendanceSummaryVO mySummary(String month) {
        Employee employee = employeeService.getCurrentEmployee();
        return buildSummary(employee, myRecords(month));
    }

    @Override
    public List<AttendanceSummaryVO> allSummary(String month, Long departmentId) {
        YearMonth ym = parseMonth(month);
        List<Employee> employees = employeeService.list(new LambdaQueryWrapper<Employee>()
                .eq(departmentId != null, Employee::getDepartmentId, departmentId));
        if (employees.isEmpty()) {
            return List.of();
        }
        List<Long> employeeIds = employees.stream().map(Employee::getId).toList();
        List<ClockInRecord> records = list(new LambdaQueryWrapper<ClockInRecord>()
                .in(ClockInRecord::getEmployeeId, employeeIds)
                .between(ClockInRecord::getWorkDate, ym.atDay(1), ym.atEndOfMonth()));
        AttendanceRule rule = activeRule();
        Map<Long, List<ClockInRecord>> grouped = records.stream()
                .collect(Collectors.groupingBy(ClockInRecord::getEmployeeId));

        return employees.stream()
                .map(emp -> buildSummary(emp, toDaily(rule, grouped.getOrDefault(emp.getId(), List.of()))))
                .toList();
    }

    @Override
    public List<AttendanceSummaryVO> deptSummary(String month) {
        List<Long> scope = employeeService.currentManagedEmployeeIds();
        if (scope != null && scope.isEmpty()) {
            return List.of();
        }
        YearMonth ym = parseMonth(month);
        List<Employee> employees = employeeService.list(new LambdaQueryWrapper<Employee>()
                .in(scope != null, Employee::getId, scope));
        if (employees.isEmpty()) {
            return List.of();
        }
        List<Long> employeeIds = employees.stream().map(Employee::getId).toList();
        List<ClockInRecord> records = list(new LambdaQueryWrapper<ClockInRecord>()
                .in(ClockInRecord::getEmployeeId, employeeIds)
                .between(ClockInRecord::getWorkDate, ym.atDay(1), ym.atEndOfMonth()));
        AttendanceRule rule = activeRule();
        Map<Long, List<ClockInRecord>> grouped = records.stream()
                .collect(Collectors.groupingBy(ClockInRecord::getEmployeeId));
        return employees.stream()
                .map(emp -> buildSummary(emp, toDaily(rule, grouped.getOrDefault(emp.getId(), List.of()))))
                .toList();
    }

    @Override
    public EmployeeMonthReportVO employeeReport(Long employeeId, String month) {
        Employee employee = employeeService.getById(employeeId);
        if (employee == null) {
            throw new BusinessException(404, "员工不存在");
        }
        // 数据权限：部门主管仅能查看本部门员工，HR/管理员不限
        if (!UserContext.hasAuthority("attendance:view:all")) {
            List<Long> scope = employeeService.currentManagedEmployeeIds();
            if (scope != null && !scope.contains(employeeId)) {
                throw new BusinessException(403, "无权限查看该员工的考勤（非本部门）");
            }
        }
        YearMonth ym = parseMonth(month);
        List<ClockInRecord> records = list(new LambdaQueryWrapper<ClockInRecord>()
                .eq(ClockInRecord::getEmployeeId, employeeId)
                .between(ClockInRecord::getWorkDate, ym.atDay(1), ym.atEndOfMonth())
                .orderByAsc(ClockInRecord::getClockTime));
        List<DailyAttendanceVO> daily = toDaily(activeRule(), records);

        EmployeeMonthReportVO vo = new EmployeeMonthReportVO();
        vo.setEmployeeName(employee.getName());
        vo.setSummary(buildSummary(employee, daily));
        vo.setRecords(daily);
        return vo;
    }

    /** 把某员工的打卡流水按日期聚合为每日考勤记录。 */
    private List<DailyAttendanceVO> toDaily(AttendanceRule rule, List<ClockInRecord> records) {
        Map<LocalDate, List<ClockInRecord>> byDate = records.stream()
                .collect(Collectors.groupingBy(ClockInRecord::getWorkDate));
        List<DailyAttendanceVO> result = new ArrayList<>();
        for (LocalDate date : byDate.keySet().stream().sorted().toList()) {
            List<ClockInRecord> dayRecords = byDate.get(date);
            LocalDateTime in = findByType(dayRecords, CHECK_IN);
            LocalDateTime out = findByType(dayRecords, CHECK_OUT);
            DailyAttendanceVO vo = new DailyAttendanceVO();
            vo.setWorkDate(date);
            vo.setCheckInTime(in);
            vo.setCheckOutTime(out);
            vo.setStatus(calculator.dailyStatus(rule, date, in, out));
            result.add(vo);
        }
        return result;
    }

    private LocalDateTime findByType(List<ClockInRecord> records, String type) {
        return records.stream()
                .filter(r -> type.equals(r.getClockType()))
                .map(ClockInRecord::getClockTime)
                .findFirst()
                .orElse(null);
    }

    private AttendanceSummaryVO buildSummary(Employee employee, List<DailyAttendanceVO> daily) {
        AttendanceSummaryVO vo = new AttendanceSummaryVO();
        vo.setEmployeeId(employee.getId());
        vo.setEmployeeName(employee.getName());
        vo.setAttendanceDays((int) daily.stream()
                .filter(d -> !AttendanceCalculator.ABSENT.equals(d.getStatus())
                        && !AttendanceCalculator.MISSING.equals(d.getStatus())).count());
        vo.setLateCount((int) daily.stream()
                .filter(d -> AttendanceCalculator.LATE.equals(d.getStatus())).count());
        vo.setEarlyCount((int) daily.stream()
                .filter(d -> AttendanceCalculator.EARLY.equals(d.getStatus())).count());
        vo.setMissingCount((int) daily.stream()
                .filter(d -> AttendanceCalculator.MISSING.equals(d.getStatus())).count());
        vo.setAbsentCount((int) daily.stream()
                .filter(d -> AttendanceCalculator.ABSENT.equals(d.getStatus())).count());
        return vo;
    }

    private AttendanceRule activeRule() {
        AttendanceRule rule = ruleMapper.selectOne(new LambdaQueryWrapper<AttendanceRule>()
                .eq(AttendanceRule::getEnabled, 1)
                .orderByDesc(AttendanceRule::getId)
                .last("LIMIT 1"));
        if (rule == null) {
            throw new BusinessException(500, "考勤规则未配置");
        }
        return rule;
    }

    private String buildLocation(ClockInDTO dto) {
        if (dto == null) {
            return null;
        }
        if (StringUtils.hasText(dto.getAddress())) {
            return dto.getAddress();
        }
        if (dto.getLatitude() != null && dto.getLongitude() != null) {
            return dto.getLatitude() + "," + dto.getLongitude();
        }
        return null;
    }

    private YearMonth parseMonth(String month) {
        try {
            return YearMonth.parse(month, MONTH_FORMATTER);
        } catch (Exception e) {
            throw new BusinessException(400, "月份格式错误，应为 yyyy-MM");
        }
    }
}
