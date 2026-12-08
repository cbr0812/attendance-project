package com.attendance.attendance_system.controller;

import com.attendance.attendance_system.common.Result;
import com.attendance.attendance_system.dto.ShiftDTO;
import com.attendance.attendance_system.entity.ShiftSchedule;
import com.attendance.attendance_system.service.ShiftService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

/**
 * 排班接口。
 */
@RestController
@RequestMapping("/api/shift")
@RequiredArgsConstructor
public class ShiftController {

    private final ShiftService shiftService;

    /** 查询某日排班。 */
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('shift:manage')")
    public Result<List<ShiftSchedule>> list(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date) {
        return Result.ok(shiftService.listByDate(date));
    }

    /** 新增/更新排班。 */
    @PostMapping
    @PreAuthorize("hasAuthority('shift:manage')")
    public Result<ShiftSchedule> create(@Valid @RequestBody ShiftDTO dto) {
        return Result.ok(shiftService.create(dto));
    }

    /** 删除排班。 */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('shift:manage')")
    public Result<Void> delete(@PathVariable Long id) {
        shiftService.delete(id);
        return Result.ok();
    }
}
