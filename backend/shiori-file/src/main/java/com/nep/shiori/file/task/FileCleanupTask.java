package com.nep.shiori.file.task;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.nep.shiori.common.utils.TimeUtils;
import com.nep.shiori.file.config.properties.FileProperties;
import com.nep.shiori.file.mapper.FileObjectMapper;
import com.nep.shiori.file.model.entity.FileObject;
import com.nep.shiori.file.model.enums.FileStatus;
import com.nep.shiori.file.storage.ObjectStorageService;
import com.nep.shiori.infra.mybatis.PageUtils;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 文件定时清理任务
 * 通过配置开关控制启用，按固定批次完成上传超时状态收敛与已删正式文件的延迟物理回收
 * 暂存区 (staging/) 对象交由私有桶 S3 生命周期规则自动过期清理
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "shiori.file.cleanup", name = "enabled", havingValue = "true")
public class FileCleanupTask {

    private final FileObjectMapper fileObjectMapper;
    private final ObjectStorageService objectStorageService;
    private final FileProperties fileProperties;

    /**
     * 定时调度入口
     * 依次执行上传超时状态收敛与已删正式文件延迟物理清理
     */
    @Scheduled(cron = "${shiori.file.cleanup.cron}")
    public void cleanup() {
        OffsetDateTime now = TimeUtils.utcNow();
        int batchSize = fileProperties.cleanup().batchSize();
        expireTimeoutUploads(now, batchSize);
        purgeDeletedFiles(now, batchSize);
    }

    /**
     * 批量将超过预签名有效期仍处于上传中的记录收敛为过期状态
     *
     * @param now       当前基准时间 (UTC)
     * @param batchSize 单次最大更新条数
     */
    private void expireTimeoutUploads(OffsetDateTime now, int batchSize) {
        int expired = fileObjectMapper.expireTimeoutUploads(now, batchSize);
        if (expired > 0) {
            log.info("已将超时未确认的上传记录标记为过期: expired={}", expired);
        }
    }

    /**
     * 物理清理已超过删除宽限期的逻辑删除文件
     *
     * @param now       当前基准时间 (UTC)
     * @param batchSize 单次最大扫描条数
     */
    private void purgeDeletedFiles(OffsetDateTime now, int batchSize) {
        OffsetDateTime deadline = now.minus(fileProperties.cleanup().deleteGracePeriod());
        LambdaQueryWrapper<FileObject> wrapper = new LambdaQueryWrapper<FileObject>()
                .select(FileObject::getId, FileObject::getBucket, FileObject::getObjectKey)
                .eq(FileObject::getStatus, FileStatus.DELETED)
                .isNull(FileObject::getPurgedAt)
                .lt(FileObject::getDeletedAt, deadline)
                .orderByAsc(FileObject::getDeletedAt);

        List<FileObject> fileObjects = PageUtils.selectLimit(fileObjectMapper, wrapper, batchSize);
        if (fileObjects.isEmpty()) {
            return;
        }
        int purged = purgeObjectBatch(fileObjects, now);
        log.info("已物理清理已删除文件: scanned={}, purged={}", fileObjects.size(), purged);
    }

    /**
     * 按存储桶分组批量删除物理对象并幂等回写清理时间
     *
     * @param files 待清理的文件记录列表
     * @param now   当前基准时间 (UTC)
     * @return 实际回写清理时间成功的记录数
     */
    private int purgeObjectBatch(List<FileObject> files, OffsetDateTime now) {
        Map<String, List<FileObject>> filesByBucket = files.stream()
                .collect(Collectors.groupingBy(FileObject::getBucket));
        List<Long> purgedIds = new ArrayList<>();

        for (Map.Entry<String, List<FileObject>> entry : filesByBucket.entrySet()) {
            String bucket = entry.getKey();
            List<FileObject> bucketFiles = entry.getValue();
            List<String> keys = bucketFiles.stream()
                    .map(FileObject::getObjectKey)
                    .toList();

            try {
                // 仅回写存储层确认删除成功的记录，失败项保留待下轮重试
                Set<String> deletedKeys = objectStorageService.deleteObjects(bucket, keys);
                for (FileObject fileObject : bucketFiles) {
                    if (deletedKeys.contains(fileObject.getObjectKey())) {
                        purgedIds.add(fileObject.getId());
                    }
                }
            } catch (RuntimeException ex) {
                // 单桶异常隔离，避免单个存储桶故障阻断其余桶清理
                log.warn("按桶批量删除存储对象失败，等待下次调度重试: bucket={}, count={}", bucket, keys.size(), ex);
            }
        }

        if (purgedIds.isEmpty()) {
            return 0;
        }

        return fileObjectMapper.update(null, new LambdaUpdateWrapper<FileObject>()
                .in(FileObject::getId, purgedIds)
                .isNull(FileObject::getPurgedAt)
                .set(FileObject::getPurgedAt, now)
                .set(FileObject::getUpdatedAt, now));
    }
}
