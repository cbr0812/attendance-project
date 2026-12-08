package com.attendance.attendance_system.service;

/**
 * 人脸识别服务（1:1 人脸比对）。
 */
public interface FaceRecognitionService {

    /**
     * 将现场采集的人脸与预存底图进行 1:1 比对。
     *
     * @param capturedBase64  现场采集的人脸照片（base64）
     * @param referenceBase64 预存的人脸底图（base64）
     * @return 是否判定为同一人
     */
    boolean match(String capturedBase64, String referenceBase64);
}
