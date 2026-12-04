package com.nep.shiori.file.model;

/**
 * 对象存储中已落盘对象的元信息快照
 *
 * @param contentLength 对象真实字节大小
 * @param contentType   对象 MIME 类型
 * @param eTag          对象原始 ETag (供 If-Match / CopySourceIfMatch 条件校验透传)
 */
public record StoredObjectMeta(
        long contentLength,
        String contentType,
        String eTag) {
}
