package com.attendance.attendance_system.service;

import com.attendance.attendance_system.entity.AttendanceRule;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 考勤状态计算器：依据考勤规则，把打卡流水换算为每日状态与单次打卡即时校验状态。
 */
@Component
public class AttendanceCalculator {

    public static final String PRESENT = "出勤";
    public static final String LATE = "迟到";
    public static final String EARLY = "早退";
    public static final String ABSENT = "旷工";
    public static final String MISSING = "缺卡";

    /**
     * 计算某工作日的最终考勤状态。
     *
     * @param checkIn  上班打卡时间（可空）
     * @param checkOut 下班打卡时间（可空）
     */
    public String dailyStatus(AttendanceRule rule, LocalDate workDate,
                              LocalDateTime checkIn, LocalDateTime checkOut) {
        if (checkIn == null && checkOut == null) {
            // 有排班但零打卡：过去的日期判为旷工，当天判为缺卡（尚未打卡完）
            return workDate.isBefore(LocalDate.now()) ? ABSENT : MISSING;
        }
        if (checkIn == null || checkOut == null) {
            return MISSING;
        }

        LocalTime in = checkIn.toLocalTime();
        LocalTime out = checkOut.toLocalTime();
        int lateGrace = rule.getLateGraceMinutes() == null ? 0 : rule.getLateGraceMinutes();
        int earlyGrace = rule.getEarlyLeaveMinutes() == null ? 0 : rule.getEarlyLeaveMinutes();
        LocalTime inLimit = rule.getCheckInTime().plusMinutes(lateGrace);
        LocalTime outLimit = rule.getCheckOutTime().minusMinutes(earlyGrace);

        boolean late = in.isAfter(inLimit);
        boolean early = out.isBefore(outLimit);

        if (late && rule.getAbsentMinutes() != null && rule.getAbsentMinutes() > 0) {
            long lateMinutes = Duration.between(inLimit, in).toMinutes();
            if (lateMinutes >= rule.getAbsentMinutes()) {
                return ABSENT;
            }
        }
        if (late) {
            return LATE;
        }
        if (early) {
            return EARLY;
        }
        return PRESENT;
    }

    /** 单次打卡的即时校验状态：CHECK_IN -> NORMAL/LATE；CHECK_OUT -> NORMAL/EARLY。 */
    public String verifyStatus(AttendanceRule rule, String clockType, LocalDateTime time) {
        if ("CHECK_OUT".equals(clockType)) {
            int grace = rule.getEarlyLeaveMinutes() == null ? 0 : rule.getEarlyLeaveMinutes();
            return time.toLocalTime().isBefore(rule.getCheckOutTime().minusMinutes(grace)) ? "EARLY" : "NORMAL";
        }
        int grace = rule.getLateGraceMinutes() == null ? 0 : rule.getLateGraceMinutes();
        return time.toLocalTime().isAfter(rule.getCheckInTime().plusMinutes(grace)) ? "LATE" : "NORMAL";
    }
}
