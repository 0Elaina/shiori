package com.nep.shiori.file.model;

import java.time.OffsetDateTime;
import java.util.Map;

/**
 * 预签名上传签发结果
 *
 * @param uploadUrl 预签名直传 URL
 * @param headers   客户端直传时必须携带的请求头
 * @param expiresAt 上传凭证过期时间 (UTC)
 */
public record PresignedUploadResult(
        String uploadUrl,
        Map<String, String> headers,
        OffsetDateTime expiresAt) {
}
