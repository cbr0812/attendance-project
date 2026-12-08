package com.attendance.attendance_system.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 百度智能云人脸识别配置，可在 application.yml 中覆盖。
 */
@Data
@Component
@ConfigurationProperties(prefix = "baidu.face")
public class BaiduFaceProperties {

    /** 百度云 API Key */
    private String apiKey;

    /** 百度云 Secret Key */
    private String secretKey;

    /** 相似度阈值，得分超过该值判定为同一人（推荐 80） */
    private double threshold = 80.0;
}
