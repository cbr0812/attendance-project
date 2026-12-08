package com.attendance.attendance_system.task;

import com.attendance.attendance_system.entity.AttendanceDaily;
import com.attendance.attendance_system.entity.AttendanceRule;
import com.attendance.attendance_system.entity.ClockInRecord;
import com.attendance.attendance_system.entity.ShiftSchedule;
import com.attendance.attendance_system.mapper.AttendanceDailyMapper;
import com.attendance.attendance_system.mapper.ClockInRecordMapper;
import com.attendance.attendance_system.mapper.ShiftScheduleMapper;
import com.attendance.attendance_system.service.AttendanceCalculator;
import com.attendance.attendance_system.service.AttendanceRuleService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 考勤日结定时任务（防作弊亮点）：
 * 每天凌晨比对排班表与打卡流水，自动计算当日状态并把「有排班零打卡」标记为旷工，
 * 结果写入 attendance_daily。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AttendanceScheduler {

    private final ShiftScheduleMapper shiftMapper;
    private final ClockInRecordMapper clockMapper;
    private final AttendanceDailyMapper dailyMapper;
    private final AttendanceRuleService ruleService;
    private final AttendanceCalculator calculator;

    /** 每天 01:00 执行。 */
    @Scheduled(cron = "0 0 1 * * *")
    public void computeYesterday() {
        computeFor(LocalDate.now().minusDays(1));
    }

    /** 对指定日期执行日结（供手动触发/测试）。 */
    public int computeFor(LocalDate target) {
        AttendanceRule rule = ruleService.getActive();
        List<ShiftSchedule> shifts = shiftMapper.selectList(new LambdaQueryWrapper<ShiftSchedule>()
                .eq(ShiftSchedule::getWorkDate, target));
        int count = 0;
        for (ShiftSchedule shift : shifts) {
            if ("休息".equals(shift.getShiftName())) {
                continue;
            }
            Long employeeId = shift.getEmployeeId();
            List<ClockInRecord> records = clockMapper.selectList(new LambdaQueryWrapper<ClockInRecord>()
                    .eq(ClockInRecord::getEmployeeId, employeeId)
                    .eq(ClockInRecord::getWorkDate, target)
                    .orderByAsc(ClockInRecord::getClockTime));
            ClockInRecord in = findByType(records, "CHECK_IN");
            ClockInRecord out = findByType(records, "CHECK_OUT");
            String status = calculator.dailyStatus(rule, target,
                    in == null ? null : in.getClockTime(),
                    out == null ? null : out.getClockTime());

            upsertDaily(employeeId, target, status, in, out);
            count++;
        }
        log.info("考勤日结完成：{}，{} 人", target, count);
        return count;
    }

    private void upsertDaily(Long employeeId, LocalDate date, String status,
                             ClockInRecord in, ClockInRecord out) {
        AttendanceDaily daily = dailyMapper.selectOne(new LambdaQueryWrapper<AttendanceDaily>()
                .eq(AttendanceDaily::getEmployeeId, employeeId)
                .eq(AttendanceDaily::getWorkDate, date));
        if (daily == null) {
            daily = new AttendanceDaily();
            daily.setEmployeeId(employeeId);
            daily.setWorkDate(date);
        }
        daily.setStatus(status);
        daily.setCheckInId(in == null ? null : in.getId());
        daily.setCheckOutId(out == null ? null : out.getId());
        daily.setComputedAt(LocalDateTime.now());
        if (daily.getId() == null) {
            dailyMapper.insert(daily);
        } else {
            dailyMapper.updateById(daily);
        }
    }

    private ClockInRecord findByType(List<ClockInRecord> records, String type) {
        return records.stream().filter(r -> type.equals(r.getClockType())).findFirst().orElse(null);
    }
}
