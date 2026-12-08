package com.attendance.attendance_system.aspect;

import com.attendance.attendance_system.common.OperationLog;
import com.attendance.attendance_system.entity.SysOperationLog;
import com.attendance.attendance_system.mapper.SysOperationLogMapper;
import com.attendance.attendance_system.security.LoginUser;
import com.attendance.attendance_system.security.UserContext;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;

/**
 * 操作日志切面：拦截标注了 {@link OperationLog} 的方法，记录操作人到 sys_operation_log。
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class OperationLogAspect {

    private final SysOperationLogMapper logMapper;

    @Around("@annotation(operationLog)")
    public Object around(ProceedingJoinPoint joinPoint, OperationLog operationLog) throws Throwable {
        SysOperationLog entity = new SysOperationLog();
        LoginUser user = UserContext.get();
        if (user != null) {
            entity.setUserId(user.userId());
            entity.setUsername(user.username());
        }
        entity.setModule(operationLog.module());
        entity.setOperation(operationLog.operation());
        entity.setMethod(methodDesc(joinPoint));
        entity.setParams(paramsDesc(joinPoint.getArgs()));
        entity.setIp(currentIp());
        entity.setCreateTime(LocalDateTime.now());
        try {
            Object result = joinPoint.proceed();
            entity.setStatus(1);
            return result;
        } catch (Throwable e) {
            entity.setStatus(0);
            entity.setErrorMsg(truncate(e.getMessage(), 1000));
            throw e;
        } finally {
            try {
                logMapper.insert(entity);
            } catch (Exception ex) {
                log.error("记录操作日志失败", ex);
            }
        }
    }

    private String methodDesc(ProceedingJoinPoint joinPoint) {
        String className = joinPoint.getTarget().getClass().getSimpleName();
        return className + "." + joinPoint.getSignature().getName();
    }

    private String paramsDesc(Object[] args) {
        if (args == null || args.length == 0) {
            return null;
        }
        StringBuilder sb = new StringBuilder();
        for (Object arg : args) {
            if (arg == null || arg instanceof ServletRequest || arg instanceof ServletResponse) {
                continue;
            }
            if (sb.length() > 0) {
                sb.append(", ");
            }
            sb.append(arg);
        }
        return truncate(sb.toString(), 2000);
    }

    private String currentIp() {
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs == null) {
            return null;
        }
        HttpServletRequest request = attrs.getRequest();
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    private String truncate(String s, int max) {
        if (s == null) {
            return null;
        }
        return s.length() <= max ? s : s.substring(0, max);
    }
}
