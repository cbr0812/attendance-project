package com.attendance.attendance_system.service.impl;

import com.attendance.attendance_system.common.BusinessException;
import com.attendance.attendance_system.dto.DictItemDTO;
import com.attendance.attendance_system.dto.DictTypeDTO;
import com.attendance.attendance_system.entity.SysDictItem;
import com.attendance.attendance_system.entity.SysDictType;
import com.attendance.attendance_system.mapper.SysDictItemMapper;
import com.attendance.attendance_system.mapper.SysDictTypeMapper;
import com.attendance.attendance_system.service.DictService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 数据字典服务实现。
 */
@Service
@RequiredArgsConstructor
public class DictServiceImpl implements DictService {

    private final SysDictTypeMapper typeMapper;
    private final SysDictItemMapper itemMapper;

    @Override
    public List<SysDictItem> itemsByType(String typeCode) {
        SysDictType type = typeMapper.selectOne(new LambdaQueryWrapper<SysDictType>()
                .eq(SysDictType::getCode, typeCode));
        if (type == null) {
            return List.of();
        }
        return itemMapper.selectList(new LambdaQueryWrapper<SysDictItem>()
                .eq(SysDictItem::getTypeId, type.getId())
                .orderByAsc(SysDictItem::getSort));
    }

    @Override
    public List<SysDictType> listTypes() {
        return typeMapper.selectList(new LambdaQueryWrapper<SysDictType>().orderByAsc(SysDictType::getId));
    }

    @Override
    public SysDictType createType(DictTypeDTO dto) {
        Long count = typeMapper.selectCount(new LambdaQueryWrapper<SysDictType>()
                .eq(SysDictType::getCode, dto.getCode()));
        if (count > 0) {
            throw new BusinessException(400, "字典类型编码已存在");
        }
        SysDictType type = new SysDictType();
        type.setCode(dto.getCode());
        type.setName(dto.getName());
        type.setRemark(dto.getRemark());
        typeMapper.insert(type);
        return type;
    }

    @Override
    public SysDictType updateType(Long id, DictTypeDTO dto) {
        SysDictType type = typeMapper.selectById(id);
        if (type == null) {
            throw new BusinessException(404, "字典类型不存在");
        }
        type.setName(dto.getName());
        type.setRemark(dto.getRemark());
        typeMapper.updateById(type);
        return type;
    }

    @Override
    public void deleteType(Long id) {
        itemMapper.delete(new LambdaQueryWrapper<SysDictItem>().eq(SysDictItem::getTypeId, id));
        typeMapper.deleteById(id);
    }

    @Override
    public SysDictItem createItem(DictItemDTO dto) {
        SysDictItem item = new SysDictItem();
        item.setTypeId(dto.getTypeId());
        item.setLabel(dto.getLabel());
        item.setValue(dto.getValue());
        item.setSort(dto.getSort() == null ? 0 : dto.getSort());
        item.setEnabled(dto.getEnabled() == null ? 1 : dto.getEnabled());
        itemMapper.insert(item);
        return item;
    }

    @Override
    public SysDictItem updateItem(Long id, DictItemDTO dto) {
        SysDictItem item = itemMapper.selectById(id);
        if (item == null) {
            throw new BusinessException(404, "字典项不存在");
        }
        item.setLabel(dto.getLabel());
        item.setValue(dto.getValue());
        item.setSort(dto.getSort());
        item.setEnabled(dto.getEnabled());
        itemMapper.updateById(item);
        return item;
    }

    @Override
    public void deleteItem(Long id) {
        itemMapper.deleteById(id);
    }
}
