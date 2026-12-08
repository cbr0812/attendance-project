package com.attendance.attendance_system.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 人脸底图录入请求体。
 */
@Data
public class FaceRegisterDTO {

    @NotBlank(message = "人脸照片不能为空")
    private String photo;
}
