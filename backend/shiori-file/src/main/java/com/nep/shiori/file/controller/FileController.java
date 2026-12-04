package com.nep.shiori.file.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.nep.shiori.common.api.ApiResponse;
import com.nep.shiori.common.context.AuthContext;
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
 * 用户端文件控制器
 * 提供文件直传预签名申请、上传完成确认及本人文件详情查询接口
 */
@Tag(name = "文件接口")
@RestController
@RequestMapping("/api/v1/files")
@RequiredArgsConstructor
public class FileController {

    private final FileUploadService fileUploadService;
    private final FileAssetService fileAssetService;

    /**
     * 申请文件预签名上传凭证
     *
     * @param request 预签名上传请求参数
     * @return 预签名上传凭证响应
     */
    @Operation(summary = "申请文件预签名上传凭证")
    @PostMapping("/uploads/presign")
    public ApiResponse<PresignUploadVO> presignUpload(@Valid @RequestBody PresignUploadRequest request) {
        return ApiResponse.success(fileUploadService.presignUpload(request, AuthContext.requireUser()));
    }

    /**
     * 确认文件上传完成
     *
     * @param fileId 文件主键 ID
     * @return 可用状态的文件资产视图响应
     */
    @Operation(summary = "确认文件上传完成")
    @PostMapping("/uploads/{fileId}/complete")
    public ApiResponse<FileObjectVO> completeUpload(
            @PathVariable @Positive(message = "文件 ID 必须大于 0") Long fileId) {
        return ApiResponse.success(fileUploadService.completeUpload(fileId, AuthContext.requireUser()));
    }

    /**
     * 查询本人上传的未删除文件详情
     *
     * @param fileId 文件主键 ID
     * @return 文件资产视图响应
     */
    @Operation(summary = "查询本人文件详情")
    @GetMapping("/{fileId}")
    public ApiResponse<FileObjectVO> getFile(
            @PathVariable @Positive(message = "文件 ID 必须大于 0") Long fileId) {
        return ApiResponse.success(fileAssetService.getUserFile(fileId, AuthContext.requireUser()));
    }
}
