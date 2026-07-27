package com.example.payment.utilities;

import lombok.Getter;

@Getter
public enum ResponseCode {
    APPROVED("00", "정상승인"),
    INSUFFICIENT("51", "잔액부족"),
    BLOCKED("62", "제한카드");

    private final String code;
    private final String desc;
    ResponseCode(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
