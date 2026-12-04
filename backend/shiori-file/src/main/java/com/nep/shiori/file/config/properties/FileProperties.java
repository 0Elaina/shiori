package com.nep.shiori.file.config.properties;

import java.time.Duration;
import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.util.unit.DataSize;
import org.springframework.validation.annotation.Validated;

import com.nep.shiori.common.context.AccountType;
import com.nep.shiori.file.model.enums.FileVisibility;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * 文件模块配置属性
 * 集中绑定对象存储双桶参数、上传体积限制与定时清理配置
 */
@Validated
@ConfigurationProperties(prefix = "shiori.file")
public record FileProperties(
        @NotNull @Valid Storage storage,
        @NotNull @Valid Upload upload,
        @NotNull @Valid Cleanup cleanup) {

    /**
     * 对象存储配置项
     */
    public record Storage(
            @NotBlank String endpoint,
            @NotBlank String publicBaseUrl,
            @NotBlank String region,
            @NotBlank String accessKey,
            @NotBlank String secretKey,
            @NotBlank String publicBucket,
            @NotBlank String privateBucket,
            @NotNull Boolean pathStyleAccess,
            @NotNull Boolean autoInitBuckets,
            List<String> corsAllowedOrigins,
            @NotNull Duration uploadUrlExpire,
            @NotNull Duration downloadUrlExpire) {

        public Storage {
            publicBaseUrl = publicBaseUrl == null ? null : publicBaseUrl.strip().replaceAll("/+$", "");
            corsAllowedOrigins = corsAllowedOrigins == null ? List.of() : List.copyOf(corsAllowedOrigins);
        }

        /**
         * 根据文件可见性解析目标存储桶名称
         *
         * @param visibility 文件可见性
         * @return 对应的存储桶名称
         */
        public String resolveBucket(FileVisibility visibility) {
            return switch (visibility) {
                case PUBLIC -> publicBucket;
                case PRIVATE -> privateBucket;
            };
        }

        /**
         * 基于公开访问前缀拼接对象公开访问地址
         *
         * @param objectKey 桶内对象键
         * @return 完整公开访问 URL
         */
        public String buildPublicUrl(String objectKey) {
            String normalizedKey = objectKey.strip().replaceAll("^/+", "");
            return publicBaseUrl + "/" + normalizedKey;
        }
    }

    /**
     * 上传大小限制配置项
     */
    public record Upload(
            @NotNull DataSize userMaxSize,
            @NotNull DataSize adminMaxSize) {

        /**
         * 按账号类型获取允许的最大上传字节数
         *
         * @param accountType 账号类型
         * @return 最大允许字节数
         */
        public long maxSizeBytes(AccountType accountType) {
            return switch (accountType) {
                case USER -> userMaxSize.toBytes();
                case ADMIN -> adminMaxSize.toBytes();
            };
        }
    }

    /**
     * 文件定时清理配置项
     */
    public record Cleanup(
            @NotNull Boolean enabled,
            @NotBlank String cron,
            @NotNull Duration deleteGracePeriod,
            @NotNull @Positive Integer batchSize) {
    }
}
