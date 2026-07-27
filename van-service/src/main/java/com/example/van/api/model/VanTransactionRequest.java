package com.example.van.api.model;

import com.example.van.core.domain.VanTransaction;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.NoArgsConstructor;

import javax.validation.constraints.*;

@Getter
@NoArgsConstructor
@ApiModel(description = "주문 요청 DTO")
public class VanTransactionRequest {

    @NotBlank(message = "빈 문자열은 불가능합니다.")
    @Size(max = 13, message = "useId는 13자 이내입니다.")
    @ApiModelProperty(value="거래 요청자", position = 1, example = "chris")
    private String userId;

    @NotBlank(message = "상품명은 필수입니다.")
    @Size(max = 30, message = "상품명은 30자 이내입니다.")
    @ApiModelProperty(value="상품명", position = 2, example = "chocolate")
    private String productName;

    @NotNull(message = "가격을 입력해주세요")
    @Digits(integer = 15, fraction = 0, message = "금액 형식은 정수 15자리까지 입니다.")
    @Min(value = 1, message = "금액은 1원 이상이어야 합니다.")
    @ApiModelProperty(value = "결제 요청 금액", position = 3, example = "5000")
    private Long amount;

    public VanTransaction toEntity() {
        return VanTransaction.builder()
                .userId(userId)
                .productName(productName)
                .amount(amount)
                .build();
    }
}
