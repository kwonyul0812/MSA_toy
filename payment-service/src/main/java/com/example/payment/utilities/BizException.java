package com.example.payment.utilities;

import lombok.Getter;

@Getter
public class BizException extends RuntimeException {    // 비즈니스 예외(RuntimeException -> 자동 롤백)
    private final ErrorCode errorCode;

    public BizException(ErrorCode ec) {
        super(ec.getMessage());
        this.errorCode = ec;
    }
}
