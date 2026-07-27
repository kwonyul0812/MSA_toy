package com.example.payment.api.model;

import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class PaymentRequest {
    private Long tranId;
    private Long cardId;
    private Long amount;
}
