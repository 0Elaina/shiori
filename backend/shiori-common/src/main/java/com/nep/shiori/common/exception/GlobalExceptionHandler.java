package com.nep.shiori.common.exception;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.BindException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.ServletRequestBindingException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import com.nep.shiori.common.api.ApiCode;
import com.nep.shiori.common.api.ApiResponse;
import com.nep.shiori.common.api.FieldError;

import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiResponse<Void>> handleBusinessException(BusinessException ex) {
        if (ex.getCause() != null) {
            log.warn("业务异常: code={}, message={}", ex.getApiCode().code(), ex.getMessage(), ex);
        } else {
            log.warn("业务异常: code={}, message={}", ex.getApiCode().code(), ex.getMessage());
        }
        return buildResponse(ex.getApiCode(), ex.getMessage(), null);
    }

    @ExceptionHandler(BindException.class)
    public ResponseEntity<ApiResponse<Void>> handleBindException(BindException ex) {
        List<FieldError> errors = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> new FieldError(error.getField(), error.getDefaultMessage()))
                .toList();
        log.warn("参数绑定校验失败: {}", errors);
        return buildResponse(ApiCode.VALIDATION_ERROR, ApiCode.VALIDATION_ERROR.message(), errors);
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<ApiResponse<Void>> handleHandlerMethodValidationException(
            HandlerMethodValidationException ex) {
        List<FieldError> errors = ex.getParameterValidationResults().stream()
                .flatMap(result -> result.getResolvableErrors().stream().map(error -> new FieldError(
                        error instanceof org.springframework.validation.FieldError fe
                                ? fe.getField()
                                : result.getMethodParameter().getParameterName(),
                        error.getDefaultMessage())))
                .toList();
        log.warn("方法参数校验失败: {}", errors);
        return buildResponse(ApiCode.VALIDATION_ERROR, ApiCode.VALIDATION_ERROR.message(), errors);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiResponse<Void>> handleConstraintViolationException(ConstraintViolationException ex) {
        List<FieldError> errors = ex.getConstraintViolations().stream()
                .map(violation -> new FieldError(
                        extractFieldName(violation.getPropertyPath().toString()),
                        violation.getMessage()))
                .toList();
        log.warn("约束校验失败: {}", errors);
        return buildResponse(ApiCode.VALIDATION_ERROR, ApiCode.VALIDATION_ERROR.message(), errors);
    }

    @ExceptionHandler({
            HttpMessageNotReadableException.class,
            MissingServletRequestParameterException.class,
            MethodArgumentTypeMismatchException.class,
            ServletRequestBindingException.class
    })
    public ResponseEntity<ApiResponse<Void>> handleBadRequest(Exception ex) {
        log.warn("请求格式或参数错误: {}", ex.getMessage());
        return buildResponse(ApiCode.BAD_REQUEST, ApiCode.BAD_REQUEST.message(), null);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleNotFound(NoResourceFoundException ex) {
        log.warn("请求资源不存在: {}", ex.getResourcePath());
        return buildResponse(ApiCode.NOT_FOUND, ApiCode.NOT_FOUND.message(), null);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiResponse<Void>> handleMethodNotAllowed(HttpRequestMethodNotSupportedException ex) {
        log.warn("请求方法不支持: {}", ex.getMethod());
        return buildResponse(ApiCode.METHOD_NOT_ALLOWED, ApiCode.METHOD_NOT_ALLOWED.message(), null);
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ApiResponse<Void>> handleMaxUploadSizeExceeded(MaxUploadSizeExceededException ex) {
        log.warn("上传文件大小超限: {}", ex.getMessage());
        return buildResponse(ApiCode.CONTENT_TOO_LARGE, ApiCode.CONTENT_TOO_LARGE.message(), null);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiResponse<Void>> handleAuthenticationException(AuthenticationException ex) {
        log.warn("认证失败: {}", ex.getMessage());
        return buildResponse(ApiCode.UNAUTHORIZED, ApiCode.UNAUTHORIZED.message(), null);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponse<Void>> handleAccessDeniedException(AccessDeniedException ex) {
        log.warn("拒绝访问: {}", ex.getMessage());
        return buildResponse(ApiCode.FORBIDDEN, ApiCode.FORBIDDEN.message(), null);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleException(Exception ex) {
        log.error("未处理的系统异常", ex);
        return buildResponse(ApiCode.INTERNAL_ERROR, ApiCode.INTERNAL_ERROR.message(), null);
    }

    private ResponseEntity<ApiResponse<Void>> buildResponse(
            ApiCode apiCode,
            String message,
            List<FieldError> errors) {
        return ResponseEntity.status(apiCode.httpStatus())
                .body(ApiResponse.error(apiCode, message, errors));
    }

    private String extractFieldName(String propertyPath) {
        int lastDot = propertyPath.lastIndexOf('.');
        return lastDot >= 0 ? propertyPath.substring(lastDot + 1) : propertyPath;
    }
}
