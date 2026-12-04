package com.nep.shiori.file.model.vo;

import java.time.OffsetDateTime;

import com.nep.shiori.common.context.AccountType;
import com.nep.shiori.file.model.entity.FileObject;
import com.nep.shiori.file.model.enums.FileCategory;
import com.nep.shiori.file.model.enums.FileStatus;
import com.nep.shiori.file.model.enums.FileVisibility;

import lombok.Builder;

/**
 * 文件资产对外响应视图 (ID 字段统一输出为 String)
 */
@Builder
public record FileObjectVO(
        String id,
        FileCategory category,
        FileVisibility visibility,
        String objectKey,
        String url,
        String originalName,
        String contentType,
        Long fileSize,
        FileStatus status,
        String uploaderId,
        AccountType uploaderType,
        OffsetDateTime createdAt) {

    /**
     * 基于文件实体与解析后的访问地址构建视图对象
     *
     * @param file 文件实体
     * @param url  访问 URL，不可访问或列表页未签发时可为 null
     * @return 文件资产视图
     */
    public static FileObjectVO of(FileObject file, String url) {
        return builder()
                .id(String.valueOf(file.getId()))
                .category(file.getCategory())
                .visibility(file.getVisibility())
                .objectKey(file.getObjectKey())
                .url(url)
                .originalName(file.getOriginalName())
                .contentType(file.getContentType())
                .fileSize(file.getFileSize())
                .status(file.getStatus())
                .uploaderId(String.valueOf(file.getUploaderId()))
                .uploaderType(file.getUploaderType())
                .createdAt(file.getCreatedAt())
                .build();
    }
}
