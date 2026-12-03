package com.nep.shiori.common.api;

import org.springframework.http.HttpStatus;

public record ApiCode(
        HttpStatus httpStatus,
        String code,
        String message) {

    public static final ApiCode SUCCESS = new ApiCode(HttpStatus.OK, "SUCCESS", "响应成功");
    public static final ApiCode BAD_REQUEST = new ApiCode(HttpStatus.BAD_REQUEST, "BAD_REQUEST", "请求参数错误");
    public static final ApiCode VALIDATION_ERROR = new ApiCode(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "参数校验失败");
    public static final ApiCode UNAUTHORIZED = new ApiCode(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED", "未登录或登录已过期");
    public static final ApiCode FORBIDDEN = new ApiCode(HttpStatus.FORBIDDEN, "FORBIDDEN", "无权访问该资源");
    public static final ApiCode NOT_FOUND = new ApiCode(HttpStatus.NOT_FOUND, "NOT_FOUND", "请求的资源不存在");
    public static final ApiCode METHOD_NOT_ALLOWED = new ApiCode(HttpStatus.METHOD_NOT_ALLOWED, "METHOD_NOT_ALLOWED", "请求方法不支持");
    public static final ApiCode CONFLICT = new ApiCode(HttpStatus.CONFLICT, "CONFLICT", "资源状态冲突");
    public static final ApiCode CONTENT_TOO_LARGE = new ApiCode(HttpStatus.CONTENT_TOO_LARGE, "CONTENT_TOO_LARGE", "请求内容或上传文件过大");
    public static final ApiCode TOO_MANY_REQUESTS = new ApiCode(HttpStatus.TOO_MANY_REQUESTS, "TOO_MANY_REQUESTS", "请求过于频繁，请稍后再试");
    public static final ApiCode INTERNAL_ERROR = new ApiCode(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR", "服务器内部错误");
}
