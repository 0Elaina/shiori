package com.nep.shiori.file.model.vo;

import java.time.OffsetDateTime;
import java.util.Map;

import org.springframework.http.HttpMethod;

import com.nep.shiori.file.model.PresignedUploadResult;

import lombok.Builder;

/**
 * 预签名上传凭证响应视图
 */
@Builder
public record PresignUploadVO(
        String fileId,
        String uploadUrl,
        String method,
        Map<String, String> headers,
        OffsetDateTime expiresAt) {

    /**
     * 基于文件主键与预签名结果构建响应视图
     *
     * @param fileId 文件主键 ID
     * @param result 预签名上传结果
     * @return 预签名上传响应视图
     */
    public static PresignUploadVO of(Long fileId, PresignedUploadResult result) {
        return builder()
                .fileId(String.valueOf(fileId))
                .uploadUrl(result.uploadUrl())
                .method(HttpMethod.PUT.name())
                .headers(result.headers())
                .expiresAt(result.expiresAt())
                .build();
    }
}
