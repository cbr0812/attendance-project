package com.attendance.attendance_system.service.impl;

import com.attendance.attendance_system.common.BusinessException;
import com.attendance.attendance_system.config.BaiduFaceProperties;
import com.attendance.attendance_system.service.FaceRecognitionService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

/**
 * 百度智能云「人脸对比 v3」实现（1:1 人脸比对）。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BaiduFaceRecognitionServiceImpl implements FaceRecognitionService {

    private static final String TOKEN_URL = "https://aip.baidubce.com/oauth/2.0/token";
    private static final String MATCH_URL = "https://aip.baidubce.com/rest/2.0/face/v3/match";
    private static final MediaType JSON = MediaType.parse("application/json; charset=utf-8");

    private final BaiduFaceProperties props;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final OkHttpClient client = new OkHttpClient();

    private volatile String accessToken;
    private volatile long tokenExpireAt;

    @Override
    public boolean match(String capturedBase64, String referenceBase64) {
        List<Map<String, String>> faces = List.of(
                faceItem(capturedBase64),
                faceItem(referenceBase64)
        );
        String bodyJson;
        try {
            bodyJson = objectMapper.writeValueAsString(faces);
        } catch (Exception e) {
            throw new BusinessException(500, "人脸请求构造失败");
        }

        Request request = new Request.Builder()
                .url(MATCH_URL + "?access_token=" + getAccessToken())
                .post(RequestBody.create(bodyJson.getBytes(StandardCharsets.UTF_8), JSON))
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (response.body() == null) {
                throw new BusinessException(500, "人脸识别服务无响应");
            }
            JsonNode node = objectMapper.readTree(response.body().string());
            int errorCode = node.path("error_code").asInt(-1);
            if (errorCode != 0) {
                String msg = node.path("error_msg").asText("未知错误");
                log.warn("百度人脸比对失败：code={}, msg={}", errorCode, msg);
                throw new BusinessException(500, "人脸识别失败：" + msg);
            }
            double score = node.path("result").path("score").asDouble(0.0);
            log.info("百度人脸比对得分：{}，阈值：{}", score, props.getThreshold());
            return score >= props.getThreshold();
        } catch (IOException e) {
            log.error("调用百度人脸接口异常", e);
            throw new BusinessException(500, "人脸识别服务异常");
        }
    }

    private Map<String, String> faceItem(String image) {
        return Map.of(
                "image", stripBase64Prefix(image),
                "image_type", "BASE64",
                "face_type", "LIVE",
                "quality_control", "LOW"
        );
    }

    private String stripBase64Prefix(String image) {
        if (image != null && image.startsWith("data:") && image.contains(",")) {
            return image.substring(image.indexOf(",") + 1);
        }
        return image;
    }

    private synchronized String getAccessToken() {
        long now = System.currentTimeMillis();
        if (accessToken != null && now < tokenExpireAt) {
            return accessToken;
        }
        String url = TOKEN_URL
                + "?grant_type=client_credentials"
                + "&client_id=" + props.getApiKey()
                + "&client_secret=" + props.getSecretKey();
        Request request = new Request.Builder()
                .url(url)
                .post(RequestBody.create(new byte[0], JSON))
                .build();
        try (Response response = client.newCall(request).execute()) {
            if (response.body() == null) {
                throw new BusinessException(500, "获取百度 access_token 失败");
            }
            JsonNode node = objectMapper.readTree(response.body().string());
            String token = node.path("access_token").asText(null);
            if (token == null) {
                String msg = node.path("error_description").asText("未知错误");
                throw new BusinessException(500, "获取百度 access_token 失败：" + msg);
            }
            long expiresIn = node.path("expires_in").asLong(2592000L);
            this.accessToken = token;
            this.tokenExpireAt = now + expiresIn * 1000 - 60_000L;
            return token;
        } catch (IOException e) {
            log.error("获取百度 access_token 异常", e);
            throw new BusinessException(500, "获取百度 access_token 异常");
        }
    }
}
