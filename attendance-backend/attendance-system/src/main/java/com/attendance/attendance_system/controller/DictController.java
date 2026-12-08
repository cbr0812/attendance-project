package com.attendance.attendance_system.controller;

import com.attendance.attendance_system.common.OperationLog;
import com.attendance.attendance_system.common.Result;
import com.attendance.attendance_system.dto.DictItemDTO;
import com.attendance.attendance_system.dto.DictTypeDTO;
import com.attendance.attendance_system.entity.SysDictItem;
import com.attendance.attendance_system.entity.SysDictType;
import com.attendance.attendance_system.service.DictService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 数据字典接口。
 */
@RestController
@RequestMapping("/api/dict")
@RequiredArgsConstructor
public class DictController {

    private final DictService dictService;

    /** 按类型编码查询字典项（登录即可，用于下拉）。 */
    @GetMapping("/items/{code}")
    public Result<List<SysDictItem>> items(@PathVariable String code) {
        return Result.ok(dictService.itemsByType(code));
    }

    /** 字典类型列表（HR 查看）。 */
    @GetMapping("/types")
    @PreAuthorize("hasAuthority('dict:view')")
    public Result<List<SysDictType>> types() {
        return Result.ok(dictService.listTypes());
    }

    @PostMapping("/type")
    @PreAuthorize("hasAuthority('dict:manage')")
    @OperationLog(module = "数据字典", operation = "新增字典类型")
    public Result<SysDictType> createType(@Valid @RequestBody DictTypeDTO dto) {
        return Result.ok(dictService.createType(dto));
    }

    @PutMapping("/type/{id}")
    @PreAuthorize("hasAuthority('dict:manage')")
    @OperationLog(module = "数据字典", operation = "修改字典类型")
    public Result<SysDictType> updateType(@PathVariable Long id, @Valid @RequestBody DictTypeDTO dto) {
        return Result.ok(dictService.updateType(id, dto));
    }

    @DeleteMapping("/type/{id}")
    @PreAuthorize("hasAuthority('dict:manage')")
    @OperationLog(module = "数据字典", operation = "删除字典类型")
    public Result<Void> deleteType(@PathVariable Long id) {
        dictService.deleteType(id);
        return Result.ok();
    }

    @PostMapping("/item")
    @PreAuthorize("hasAuthority('dict:manage')")
    @OperationLog(module = "数据字典", operation = "新增字典项")
    public Result<SysDictItem> createItem(@Valid @RequestBody DictItemDTO dto) {
        return Result.ok(dictService.createItem(dto));
    }

    @PutMapping("/item/{id}")
    @PreAuthorize("hasAuthority('dict:manage')")
    @OperationLog(module = "数据字典", operation = "修改字典项")
    public Result<SysDictItem> updateItem(@PathVariable Long id, @Valid @RequestBody DictItemDTO dto) {
        return Result.ok(dictService.updateItem(id, dto));
    }

    @DeleteMapping("/item/{id}")
    @PreAuthorize("hasAuthority('dict:manage')")
    @OperationLog(module = "数据字典", operation = "删除字典项")
    public Result<Void> deleteItem(@PathVariable Long id) {
        dictService.deleteItem(id);
        return Result.ok();
    }
}
