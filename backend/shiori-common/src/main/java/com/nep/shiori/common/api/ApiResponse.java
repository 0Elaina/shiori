package com.nep.shiori.common.api;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiResponse<T>(
        String code,
        String message,
        T data,
        List<FieldError> errors) {

    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(
                ApiCode.SUCCESS.code(),
                ApiCode.SUCCESS.message(),
                data,
                null);
    }

    public static ApiResponse<Void> success() {
        return success(null);
    }

    public static ApiResponse<Void> error(ApiCode apiCode, String message, List<FieldError> errors) {
        return new ApiResponse<>(apiCode.code(), message, null, errors);
    }

    public static ApiResponse<Void> error(ApiCode apiCode, String message) {
        return new ApiResponse<>(apiCode.code(), message, null, null);
    }

    public static ApiResponse<Void> error(ApiCode apiCode, List<FieldError> errors) {
        return new ApiResponse<>(apiCode.code(), apiCode.message(), null, errors);
    }

    public static ApiResponse<Void> error(ApiCode apiCode) {
        return new ApiResponse<>(apiCode.code(), apiCode.message(), null, null);
    }
}
