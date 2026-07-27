package com.example.clr.api.model;

import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class PaymentEvent {
    private Long paymentId;
    private String status;
}
