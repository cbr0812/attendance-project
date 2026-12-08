package com.attendance.attendance_system.security;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * JWT 工具类（HS256）。
 * 使用 JDK 自带的 HmacSHA256 + Base64URL + Jackson 实现，
 * 避免引入 jjwt 与 Jackson 3 的版本耦合问题。
 */
@Component
public class JwtUtil {

    private static final String HMAC_ALG = "HmacSHA256";
    private static final String HEADER = "{\"alg\":\"HS256\",\"typ\":\"JWT\"}";

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final byte[] secretBytes;
    private final long expireMillis;

    public JwtUtil(@Value("${jwt.secret}") String secret,
                   @Value("${jwt.expire-hours:24}") long expireHours) {
        this.secretBytes = secret.getBytes(StandardCharsets.UTF_8);
        this.expireMillis = expireHours * 3600_000L;
    }

    /** 生成 Token，载荷包含 userId、username、roles、iat、exp。 */
    public String generateToken(Long userId, String username, List<String> roles) {
        long now = System.currentTimeMillis();
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("username", username);
        claims.put("roles", roles);
        claims.put("iat", now / 1000);
        claims.put("exp", (now + expireMillis) / 1000);

        String header = base64UrlEncode(HEADER.getBytes(StandardCharsets.UTF_8));
        String payload = base64UrlEncode(toJson(claims));
        String signingInput = header + "." + payload;
        return signingInput + "." + sign(signingInput);
    }

    /** 解析并校验 Token，失败返回 null。 */
    public LoginUser parseToken(String token) {
        try {
            String[] parts = token.split("\\.");
            if (parts.length != 3) {
                return null;
            }
            String signingInput = parts[0] + "." + parts[1];
            if (!constantTimeEquals(sign(signingInput), parts[2])) {
                return null;
            }

            Map<String, Object> claims = objectMapper.readValue(
                    base64UrlDecode(parts[1]), new TypeReference<Map<String, Object>>() {
                    });
            long exp = ((Number) claims.get("exp")).longValue();
            if (System.currentTimeMillis() / 1000 >= exp) {
                return null;
            }

            Long userId = ((Number) claims.get("userId")).longValue();
            String username = (String) claims.get("username");
            @SuppressWarnings("unchecked")
            List<String> roles = (List<String>) claims.get("roles");
            if (roles == null) {
                roles = List.of();
            }
            return new LoginUser(userId, username, roles);
        } catch (Exception e) {
            return null;
        }
    }

    private String sign(String input) {
        try {
            Mac mac = Mac.getInstance(HMAC_ALG);
            mac.init(new SecretKeySpec(secretBytes, HMAC_ALG));
            byte[] signature = mac.doFinal(input.getBytes(StandardCharsets.UTF_8));
            return base64UrlEncode(signature);
        } catch (Exception e) {
            throw new IllegalStateException("JWT 签名失败", e);
        }
    }

    private byte[] toJson(Object obj) {
        try {
            return objectMapper.writeValueAsBytes(obj);
        } catch (Exception e) {
            throw new IllegalStateException("JWT 序列化失败", e);
        }
    }

    private String base64UrlEncode(byte[] bytes) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private byte[] base64UrlDecode(String str) {
        return Base64.getUrlDecoder().decode(str);
    }

    private boolean constantTimeEquals(String a, String b) {
        return MessageDigest.isEqual(a.getBytes(StandardCharsets.UTF_8), b.getBytes(StandardCharsets.UTF_8));
    }
}
