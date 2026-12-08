package com.attendance.attendance_system.service;

import com.attendance.attendance_system.dto.DictItemDTO;
import com.attendance.attendance_system.dto.DictTypeDTO;
import com.attendance.attendance_system.entity.SysDictItem;
import com.attendance.attendance_system.entity.SysDictType;

import java.util.List;

/**
 * 数据字典服务。
 */
public interface DictService {

    /** 按类型编码查询字典项（用于下拉）。 */
    List<SysDictItem> itemsByType(String typeCode);

    /** 查询所有字典类型。 */
    List<SysDictType> listTypes();

    SysDictType createType(DictTypeDTO dto);

    SysDictType updateType(Long id, DictTypeDTO dto);

    void deleteType(Long id);

    SysDictItem createItem(DictItemDTO dto);

    SysDictItem updateItem(Long id, DictItemDTO dto);

    void deleteItem(Long id);
}
