package com.nep.shiori.file.model.enums;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 文件大类枚举
 * 用于对象键顶层目录归类及后续类型扩展
 */
@Getter
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public enum FileCategory {

    IMAGE("images");

    private final String keyPrefix;
}
