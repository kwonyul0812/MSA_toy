package com.example.van.api.model;

import com.example.van.core.domain.VanTransaction;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
@ApiModel(description = "주문 응답 DTO")
public class VanTransactionResponse {

    @ApiModelProperty(value = "거래 ID", position = 1, example = "1")
    private Long tranId;

    @ApiModelProperty(value = "거래 요청자", position = 2, example = "김길동")
    private String userId;

    @ApiModelProperty(value = "상품명", position = 3, example = "초콜릿")
    private String productName;

    @ApiModelProperty(value = "결제 요청 금액", position = 4, example = "3000")
    private Long amount;

    @ApiModelProperty(value = "결제 요청 금액", position = 4, example = "3000")
    private String status;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @JsonSerialize(using = LocalDateTimeSerializer.class)
    @ApiModelProperty(value = "생성 시간", position = 5, example = "2026-07-06T18:36:50")
    private LocalDateTime createdAt;

    public static VanTransactionResponse from(VanTransaction saved) {
        return new VanTransactionResponse(saved.getTranId(),
                saved.getUserId(),
                saved.getProductName(),
                saved.getAmount(),
                saved.getStatus().name(),
                saved.getCreatedAt());
    }
}
