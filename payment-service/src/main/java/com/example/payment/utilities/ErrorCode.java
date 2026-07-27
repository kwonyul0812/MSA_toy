package com.example.payment.utilities;

import lombok.Getter;

@Getter
public enum ErrorCode {

    SUCCESS         ("22_0000_000", "정상"),
    INVALID_REQUEST ("22_1001_000", "잘못된 요청"),
    TRAN_NOT_FOUND  ("22_1002_000", "거래를 찾을 수 없습니다."),
    PAYMENT_DECLINED("22_1003_000", "결제가 거절되었습니다"),
    PAYMENT_NOT_FOUND("22_1004_000", "결제를 찾을 수 없습니다."),
    INTERNAL_ERROR  ("22_9001_000", "서버 오류");

    private final String code;
    private final String message;

    ErrorCode(String code, String message) {
        this.code = code;
        this.message = message;
    }
}
