package com.nep.shiori.file.model.dto;

import com.nep.shiori.file.model.enums.FileVisibility;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * 申请单文件直传预签名凭证的请求参数
 *
 * @param originalName 原始文件名
 * @param contentType  声明的文件 MIME 类型
 * @param fileSize     声明的文件字节大小
 * @param visibility   访问可见性 (缺省为 PUBLIC)
 */
public record PresignUploadRequest(
        @NotBlank(message = "原始文件名不能为空")
        @Size(max = 255, message = "原始文件名长度不能超过 255 个字符")
        String originalName,

        @NotBlank(message = "文件 MIME 类型不能为空")
        @Size(max = 128, message = "文件 MIME 类型长度不能超过 128 个字符")
        String contentType,

        @NotNull(message = "文件大小不能为空")
        @Positive(message = "文件大小必须大于 0")
        Long fileSize,

        FileVisibility visibility) {
}
