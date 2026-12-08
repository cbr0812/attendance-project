package com.attendance.attendance_system.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;

/**
 * 当前登录用户上下文。基于 Spring Security 的 SecurityContext 读取，
 * 由 JwtAuthFilter 在请求进入时写入。
 */
public final class UserContext {

    private UserContext() {
    }

    public static LoginUser get() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof LoginUser user) {
            return user;
        }
        return null;
    }

    public static Long userId() {
        LoginUser user = get();
        return user == null ? null : user.userId();
    }

    public static List<String> roles() {
        LoginUser user = get();
        return user == null ? List.of() : user.roles();
    }

    /** 当前用户是否拥有指定权限码。 */
    public static boolean hasAuthority(String authority) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> authority.equals(a.getAuthority()));
    }
}
