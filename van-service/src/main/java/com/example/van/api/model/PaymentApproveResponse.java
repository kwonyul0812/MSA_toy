package com.example.van.api.model;

import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter
@NoArgsConstructor
public class PaymentApproveResponse {

    private Long paymentId;
    private Long tranId;
    private Long cardId;
    private Long amount;
    private String status;
    private String responseCode;
    private String correlationId;
    private LocalDateTime createdAt;
}
