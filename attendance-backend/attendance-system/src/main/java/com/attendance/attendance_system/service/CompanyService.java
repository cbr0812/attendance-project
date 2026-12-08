package com.attendance.attendance_system.service;

import com.attendance.attendance_system.dto.CompanyInfoDTO;
import com.attendance.attendance_system.entity.CompanyInfo;

/**
 * 公司信息服务。
 */
public interface CompanyService {

    CompanyInfo get();

    CompanyInfo update(CompanyInfoDTO dto);
}
