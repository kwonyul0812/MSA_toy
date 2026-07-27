package com.example.payment.api.model;

import com.example.payment.core.domain.Payment;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class PaymentResponse {

    private Long paymentId;
    private Long tranId;
    private Long cardId;
    private Long amount;
    private String status;
    private String responseCode;
    private String correlationId;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @JsonSerialize(using = LocalDateTimeSerializer.class)
    private LocalDateTime createdAt;

    public static PaymentResponse from(Payment payment) {
        return new PaymentResponse(payment.getPaymentId(),
                payment.getTranId(),
                payment.getCardId(),
                payment.getAmount(),
                payment.getStatus().name(),
                payment.getResponseCode(),
                payment.getCorrelationId(),
                payment.getCreatedAt());
    }
}
