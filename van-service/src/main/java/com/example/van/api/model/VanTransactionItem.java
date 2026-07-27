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
@ApiModel(description = "주문 단건 응답")
public class VanTransactionItem {

    @ApiModelProperty(value = "거래 ID", position = 1, example = "1")
    private Long tranId;

    @ApiModelProperty(value = "거래 요청자", position = 2, example = "hong")
    private String userId;

    @ApiModelProperty(value = "회원이름", position = 3, example = "홍길동")
    private String userName;

    @ApiModelProperty(value = "등급", position = 4, example = "VIP")
    private String grade;

    @ApiModelProperty(value = "상품명", position = 5, example = "1")
    private String productName;

    @ApiModelProperty(value = "결제 요청금액", position = 6, example = "5000")
    private Long amount;

    @ApiModelProperty(value = "거래 상태", position = 7, example = "CREATED")
    private String status;

    @ApiModelProperty(value = "승인번호", position = 8, example = "12345")
    private String approvalNo;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @JsonSerialize(using = LocalDateTimeSerializer.class)
    @ApiModelProperty(value = "거래 생성시간", position = 9, example = "2026-07-06T18:36:50")
    private LocalDateTime createdAt;

    public static VanTransactionItem from(VanTransaction vt) {
        return new VanTransactionItem(vt.getTranId(),
                vt.getUserId(),
                vt.getMember().getUserName(),
                vt.getMember().getGrade(),
                vt.getProductName(),
                vt.getAmount(),
                vt.getStatus().name(),
                vt.getApprovalNo(),
                vt.getCreatedAt());
    }
}
