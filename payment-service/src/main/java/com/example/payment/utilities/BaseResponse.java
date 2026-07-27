package com.example.payment.utilities;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class BaseResponse<T> {
    private String code;    // "22_000_000" = 성공
    private String message; // 사람이 읽는 메시지
    private T data;         // 실제 데이터 (없으면 null)

    public static <T> BaseResponse<T> ok(T data) {
        return new BaseResponse<>("22_0000_000", "SUCCESS", data);
    }

    public static <T> BaseResponse<T> fail(String code, String message) {
        return new BaseResponse<>(code, message, null);
    }
}
