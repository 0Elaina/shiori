package com.nep.shiori.file.controller;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.nep.shiori.common.api.ApiResponse;
import com.nep.shiori.common.api.PageResult;
import com.nep.shiori.common.context.AuthContext;
import com.nep.shiori.file.model.dto.FileQuery;
import com.nep.shiori.file.model.dto.PresignUploadRequest;
import com.nep.shiori.file.model.vo.FileObjectVO;
import com.nep.shiori.file.model.vo.PresignUploadVO;
import com.nep.shiori.file.service.FileAssetService;
import com.nep.shiori.file.service.FileUploadService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;

/**
 * 管理端文件控制器
 * 提供管理端文件预签名上传、分页检索、详情查询及逻辑删除接口
 */
@Tag(name = "文件管理接口")
@RestController
@RequestMapping("/api/v1/admin/files")
@RequiredArgsConstructor
public class AdminFileController {

    private final FileUploadService fileUploadService;
    private final FileAssetService fileAssetService;

    /**
     * 申请管理端文件预签名上传凭证
     *
     * @param request 预签名上传请求参数
     * @return 预签名上传凭证响应
     */
    @Operation(summary = "申请管理端文件预签名上传凭证")
    @PostMapping("/uploads/presign")
    public ApiResponse<PresignUploadVO> presignUpload(@Valid @RequestBody PresignUploadRequest request) {
        return ApiResponse.success(fileUploadService.presignUpload(request, AuthContext.requireAdmin()));
    }

    /**
     * 确认管理端文件上传完成
     *
     * @param fileId 文件主键 ID
     * @return 可用状态的文件资产视图响应
     */
    @Operation(summary = "确认管理端文件上传完成")
    @PostMapping("/uploads/{fileId}/complete")
    public ApiResponse<FileObjectVO> completeUpload(
            @PathVariable @Positive(message = "文件 ID 必须大于 0") Long fileId) {
        return ApiResponse.success(fileUploadService.completeUpload(fileId, AuthContext.requireAdmin()));
    }

    /**
     * 分页查询文件资产列表
     *
     * @param query 分页与筛选条件
     * @return 文件资产分页结果响应
     */
    @Operation(summary = "分页查询文件资产列表")
    @GetMapping
    public ApiResponse<PageResult<FileObjectVO>> pageFiles(@Valid @ParameterObject @ModelAttribute FileQuery query) {
        AuthContext.requireAdmin();
        return ApiResponse.success(fileAssetService.pageFiles(query));
    }

    /**
     * 查询任意文件资产详情
     *
     * @param fileId 文件主键 ID
     * @return 文件资产视图响应
     */
    @Operation(summary = "查询文件资产详情")
    @GetMapping("/{fileId}")
    public ApiResponse<FileObjectVO> getFile(
            @PathVariable @Positive(message = "文件 ID 必须大于 0") Long fileId) {
        AuthContext.requireAdmin();
        return ApiResponse.success(fileAssetService.getFile(fileId));
    }

    /**
     * 逻辑删除指定文件资产
     *
     * @param fileId 文件主键 ID
     * @return 空成功响应
     */
    @Operation(summary = "逻辑删除文件资产")
    @DeleteMapping("/{fileId}")
    public ApiResponse<Void> deleteFile(
            @PathVariable @Positive(message = "文件 ID 必须大于 0") Long fileId) {
        AuthContext.requireAdmin();
        fileAssetService.softDeleteFile(fileId);
        return ApiResponse.success();
    }
}
