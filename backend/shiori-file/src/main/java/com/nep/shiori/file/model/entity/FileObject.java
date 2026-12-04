package com.nep.shiori.file.model.entity;

import java.time.OffsetDateTime;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.nep.shiori.common.context.AccountType;
import com.nep.shiori.common.context.AuthAccount;
import com.nep.shiori.file.model.enums.FileCategory;
import com.nep.shiori.file.model.enums.FileStatus;
import com.nep.shiori.file.model.enums.FileVisibility;

import lombok.Getter;
import lombok.Setter;

/**
 * 通用文件资产实体，映射 file_objects 表
 */
@Getter
@Setter
@TableName("file_objects")
public class FileObject {

    @TableId(type = IdType.AUTO)
    private Long id;

    private FileCategory category;
    private FileVisibility visibility;
    private String bucket;
    private String objectKey;
    private String originalName;
    private String contentType;
    private Long fileSize;
    private String etag;
    private FileStatus status;
    private Long uploaderId;
    private AccountType uploaderType;

    private OffsetDateTime expiresAt;
    private OffsetDateTime deletedAt;

    /**
     * 底层对象物理清理时间 (UTC)
     */
    private OffsetDateTime purgedAt;

    @TableField(fill = FieldFill.INSERT)
    private OffsetDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private OffsetDateTime updatedAt;

    /**
     * 判断文件是否处于可用状态
     *
     * @return 可用返回 true，否则返回 false
     */
    public boolean isAvailable() {
        return FileStatus.AVAILABLE == status;
    }

    /**
     * 判断文件是否归属于指定认证账号
     *
     * @param account 认证账号信息
     * @return 归属匹配返回 true，否则返回 false
     */
    public boolean isOwnedBy(AuthAccount account) {
        return account != null
                && account.accountId().equals(uploaderId)
                && account.accountType() == uploaderType;
    }
}
