package com.nep.shiori.common.exception;

import com.nep.shiori.common.api.ApiCode;

import lombok.Getter;

@Getter
public class BusinessException extends RuntimeException {

    private final ApiCode apiCode;

    public BusinessException(ApiCode apiCode, String message) {
        super(message);
        this.apiCode = apiCode;
    }

    public BusinessException(ApiCode apiCode) {
        super(apiCode.message());
        this.apiCode = apiCode;
    }

    public BusinessException(ApiCode apiCode, String message, Throwable ex) {
        super(message, ex);
        this.apiCode = apiCode;
    }
}
