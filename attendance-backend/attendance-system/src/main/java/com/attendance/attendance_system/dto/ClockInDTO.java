package com.attendance.attendance_system.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 打卡请求体：指定打卡类型（上班/下班），携带位置与（可选）人脸照片。
 */
@Data
public class ClockInDTO {

    /** 打卡类型：CHECK_IN / CHECK_OUT */
    @NotBlank(message = "打卡类型不能为空")
    private String clockType;

    /** 来源：FACE / MANUAL（缺省 MANUAL） */
    private String source;

    private Double latitude;

    private Double longitude;

    private String address;

    /** 现场采集的人脸照片（base64，选填；提供则做人脸比对） */
    private String photo;
}
