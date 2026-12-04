package com.nep.shiori.file.service;

import java.time.OffsetDateTime;

import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.nep.shiori.common.api.ApiCode;
import com.nep.shiori.common.api.PageResult;
import com.nep.shiori.common.context.AuthAccount;
import com.nep.shiori.common.exception.BusinessException;
import com.nep.shiori.common.utils.SqlUtils;
import com.nep.shiori.common.utils.TimeUtils;
import com.nep.shiori.file.constants.FileApiCode;
import com.nep.shiori.file.mapper.FileObjectMapper;
import com.nep.shiori.file.model.dto.FileQuery;
import com.nep.shiori.file.model.entity.FileObject;
import com.nep.shiori.file.model.enums.FileCategory;
import com.nep.shiori.file.model.enums.FileStatus;
import com.nep.shiori.file.model.vo.FileObjectVO;
import com.nep.shiori.file.storage.ObjectStorageService;
import com.nep.shiori.infra.mybatis.PageUtils;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 文件资产管理服务
 * 提供用户文件查询、管理端分页检索、逻辑删除及面向其他业务模块的进程内文件校验与地址解析能力
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FileAssetService {

    private final FileObjectMapper fileObjectMapper;
    private final ObjectStorageService objectStorageService;

    /**
     * 查询当前用户名下的指定未删除文件详情
     *
     * @param fileId      文件主键 ID
     * @param authAccount 当前认证账号信息
     * @return 文件资产视图
     */
    public FileObjectVO getUserFile(Long fileId, AuthAccount authAccount) {
        FileObject fileObject = fileObjectMapper.selectById(fileId);
        if (fileObject == null || FileStatus.DELETED == fileObject.getStatus()) {
            throw new BusinessException(FileApiCode.FILE_NOT_FOUND);
        }
        if (!fileObject.isOwnedBy(authAccount)) {
            log.warn("无权限查看他人文件: fileId={}, operatorId={}, operatorType={}, ownerId={}, ownerType={}",
                    fileId, authAccount.accountId(), authAccount.accountType(),
                    fileObject.getUploaderId(), fileObject.getUploaderType());
            throw new BusinessException(ApiCode.FORBIDDEN, "无权限查看该文件");
        }
        return FileObjectVO.of(fileObject,
                objectStorageService.resolveAccessUrl(fileObject, authAccount.isAdminAccount()));
    }

    /**
     * 分页检索平台文件资产列表 (私有文件不批量签发临时访问链接)
     *
     * @param query 分页与筛选查询条件
     * @return 文件资产分页结果
     */
    public PageResult<FileObjectVO> pageFiles(FileQuery query) {
        LambdaQueryWrapper<FileObject> wrapper = new LambdaQueryWrapper<FileObject>()
                .eq(query.getStatus() != null, FileObject::getStatus, query.getStatus())
                .eq(query.getCategory() != null, FileObject::getCategory, query.getCategory())
                .eq(query.getVisibility() != null, FileObject::getVisibility, query.getVisibility())
                .eq(query.getUploaderId() != null, FileObject::getUploaderId, query.getUploaderId());

        if (StringUtils.hasText(query.getKeyword())) {
            wrapper.apply(SqlUtils.ilikeSql("original_name"), SqlUtils.toContainsLikePattern(query.getKeyword()));
        }
        wrapper.orderByDesc(FileObject::getCreatedAt)
                .orderByDesc(FileObject::getId);

        Page<FileObject> page = fileObjectMapper.selectPage(PageUtils.toPage(query), wrapper);
        return PageUtils.of(page, item -> FileObjectVO.of(item, objectStorageService.resolveAccessUrl(item, false)));
    }

    /**
     * 管理员查看任意文件资产详情 (可用状态的私有文件动态签发短效临时链接)
     *
     * @param fileId 文件主键 ID
     * @return 文件资产视图
     */
    public FileObjectVO getFile(Long fileId) {
        FileObject fileObject = fileObjectMapper.selectById(fileId);
        if (fileObject == null) {
            throw new BusinessException(FileApiCode.FILE_NOT_FOUND);
        }
        return FileObjectVO.of(fileObject, objectStorageService.resolveAccessUrl(fileObject, true));
    }

    /**
     * 逻辑删除指定文件记录，底层物理对象由后台定时任务在宽限期后延迟清理 (幂等)
     *
     * @param fileId 文件主键 ID
     */
    public void softDeleteFile(Long fileId) {
        FileObject fileObject = fileObjectMapper.selectById(fileId);
        if (fileObject == null) {
            throw new BusinessException(FileApiCode.FILE_NOT_FOUND);
        }
        if (FileStatus.DELETED == fileObject.getStatus()) {
            log.debug("文件已处于逻辑删除状态，跳过重复删除: fileId={}", fileId);
            return;
        }

        OffsetDateTime now = TimeUtils.utcNow();
        int updated = fileObjectMapper.update(null, new LambdaUpdateWrapper<FileObject>()
                .eq(FileObject::getId, fileId)
                .ne(FileObject::getStatus, FileStatus.DELETED)
                .set(FileObject::getStatus, FileStatus.DELETED)
                .set(FileObject::getDeletedAt, now)
                .set(FileObject::getUpdatedAt, now));
        if (updated > 0) {
            log.info("已逻辑删除文件记录，等待后台延迟物理清理: fileId={}, bucket={}, objectKey={}",
                    fileId, fileObject.getBucket(), fileObject.getObjectKey());
        } else {
            log.debug("并发逻辑删除已由其他请求完成: fileId={}", fileId);
        }
    }

    /**
     * 供下游业务模块校验并获取可用的文件实体 (一步校验存在性、可用状态、分类与归属权)
     *
     * @param fileId           文件主键 ID
     * @param owner            预期上传者账号 (为 null 时跳过归属权校验)
     * @param expectedCategory 预期文件大类 (为 null 时跳过分类校验)
     * @return 校验通过的可用文件实体
     */
    public FileObject requireAvailableFile(Long fileId, AuthAccount owner, FileCategory expectedCategory) {
        FileObject fileObject = fileObjectMapper.selectById(fileId);
        if (fileObject == null || FileStatus.DELETED == fileObject.getStatus()) {
            throw new BusinessException(FileApiCode.FILE_NOT_FOUND);
        }
        if (!fileObject.isAvailable()) {
            log.warn("业务绑定文件状态不可用: fileId={}, status={}", fileId, fileObject.getStatus());
            throw new BusinessException(FileApiCode.FILE_INVALID_STATUS, "文件尚未就绪或已失效");
        }
        if (expectedCategory != null && fileObject.getCategory() != expectedCategory) {
            log.warn("业务绑定文件大类不匹配: fileId={}, expected={}, actual={}",
                    fileId, expectedCategory, fileObject.getCategory());
            throw new BusinessException(FileApiCode.FILE_TYPE_NOT_SUPPORTED, "文件分类不符合当前业务要求");
        }
        if (owner != null && !fileObject.isOwnedBy(owner)) {
            log.warn("无权限引用他人上传的文件: fileId={}, operatorId={}, operatorType={}, ownerId={}, ownerType={}",
                    fileId, owner.accountId(), owner.accountType(),
                    fileObject.getUploaderId(), fileObject.getUploaderType());
            throw new BusinessException(ApiCode.FORBIDDEN, "无权限使用该文件");
        }
        return fileObject;
    }

    /**
     * 供下游业务模块基于冗余存储的公开对象键直接拼接公开访问 URL (零数据库查询)
     *
     * @param objectKey 桶内公开对象键
     * @return 完整公开访问 URL，对象键为空时返回 null
     */
    public String resolvePublicUrl(String objectKey) {
        return objectStorageService.resolvePublicUrl(objectKey);
    }
}
