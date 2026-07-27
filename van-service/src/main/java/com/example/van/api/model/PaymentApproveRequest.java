package com.example.van.api.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class PaymentApproveRequest {

    private Long tranId;
    private Long cardId;
    private Long amount;
}
