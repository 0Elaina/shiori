package com.nep.shiori.file.model.dto;

import com.nep.shiori.common.api.PageQuery;
import com.nep.shiori.file.model.enums.FileCategory;
import com.nep.shiori.file.model.enums.FileStatus;
import com.nep.shiori.file.model.enums.FileVisibility;

import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * 管理端文件资产分页检索条件
 */
@Getter
@Setter
public class FileQuery extends PageQuery {

    private FileStatus status;
    private FileCategory category;
    private FileVisibility visibility;
    private Long uploaderId;

    @Size(max = 100, message = "关键词长度不能超过 100 个字符")
    private String keyword;
}
