package com.nep.shiori.file.utils;

import java.time.OffsetDateTime;
import java.util.UUID;

import com.nep.shiori.common.utils.TimeUtils;
import com.nep.shiori.file.model.enums.FileType;

/**
 * 对象存储路径键工具类
 */
public final class ObjectKeyUtils {

    /**
     * 上传暂存区对象键前缀
     */
    public static final String STAGING_PREFIX = "staging/";

    private ObjectKeyUtils() {
    }

    /**
     * 按文件分类、年月与随机 UUID 生成标准对象键
     *
     * @param fileType  文件类型
     * @param timestamp 用于按年月分目录的时间戳
     * @return 标准对象键路径 (格式: <prefix>/yyyy/MM/<uuid>.<ext>)
     */
    public static String generateObjectKey(FileType fileType, OffsetDateTime timestamp) {
        String prefix = fileType.getCategory().getKeyPrefix();
        String yearMonth = timestamp.format(TimeUtils.YEAR_MONTH_FORMATTER);
        String randomName = UUID.randomUUID().toString().replace("-", "");
        return prefix + "/" + yearMonth + "/" + randomName + "." + fileType.getExtension();
    }

    /**
     * 将标准对象键转换为暂存区对象键
     *
     * @param objectKey 原始对象键
     * @return 带暂存区前缀的对象键
     */
    public static String toStagingKey(String objectKey) {
        String normalized = objectKey.strip().replaceAll("^/+", "");
        if (normalized.startsWith(STAGING_PREFIX)) {
            return normalized;
        }
        return STAGING_PREFIX + normalized;
    }
}
