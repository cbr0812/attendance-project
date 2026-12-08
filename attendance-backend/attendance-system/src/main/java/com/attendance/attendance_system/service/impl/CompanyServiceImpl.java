package com.attendance.attendance_system.service.impl;

import com.attendance.attendance_system.common.BusinessException;
import com.attendance.attendance_system.dto.CompanyInfoDTO;
import com.attendance.attendance_system.entity.CompanyInfo;
import com.attendance.attendance_system.mapper.CompanyInfoMapper;
import com.attendance.attendance_system.service.CompanyService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

/**
 * 公司信息服务实现（单行配置）。
 */
@Service
@RequiredArgsConstructor
public class CompanyServiceImpl implements CompanyService {

    private final CompanyInfoMapper companyInfoMapper;

    @Override
    public CompanyInfo get() {
        CompanyInfo info = companyInfoMapper.selectOne(new LambdaQueryWrapper<CompanyInfo>()
                .orderByAsc(CompanyInfo::getId)
                .last("LIMIT 1"));
        if (info == null) {
            throw new BusinessException(404, "公司信息未配置");
        }
        return info;
    }

    @Override
    public CompanyInfo update(CompanyInfoDTO dto) {
        CompanyInfo info = companyInfoMapper.selectOne(new LambdaQueryWrapper<CompanyInfo>()
                .orderByAsc(CompanyInfo::getId)
                .last("LIMIT 1"));
        if (info == null) {
            info = new CompanyInfo();
        }
        BeanUtils.copyProperties(dto, info);
        if (info.getId() == null) {
            companyInfoMapper.insert(info);
        } else {
            companyInfoMapper.updateById(info);
        }
        return info;
    }
}
