package com.example.payment.api.aop;

import com.example.payment.utilities.BaseResponse;
import com.example.payment.utilities.BizException;
import com.example.payment.utilities.ErrorCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(BizException.class)
    public BaseResponse<?> handle(BizException e) {
        log.warn("biz error: {}", e.getErrorCode().getCode());
        return BaseResponse.fail(e.getErrorCode().getCode(), e.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public BaseResponse<?> handleValidation(MethodArgumentNotValidException e) {
        // @Valid 로 검증한 결과(getBindingResult)의 첫번째 에러(getFieldError)의 설정된 기본 에러메시지(getDefaultMessage)
        String msg = e.getBindingResult().getFieldError().getDefaultMessage();
        return BaseResponse.fail(ErrorCode.INVALID_REQUEST.getCode(), msg);
    }

    @ExceptionHandler(Exception.class)
    public BaseResponse<?> handleEtc(Exception e) {
        log.error("unhandled", e);
        return BaseResponse.fail(ErrorCode.INTERNAL_ERROR.getCode(), ErrorCode.INTERNAL_ERROR.getMessage());
    }
}
