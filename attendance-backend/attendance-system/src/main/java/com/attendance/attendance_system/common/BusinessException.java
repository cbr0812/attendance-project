package com.attendance.attendance_system.common;

/**
 * 业务异常，携带错误码，由全局异常处理器统一转为 Result。
 */
public class BusinessException extends RuntimeException {

    private final int code;

    public BusinessException(String message) {
        this(400, message);
    }

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}
