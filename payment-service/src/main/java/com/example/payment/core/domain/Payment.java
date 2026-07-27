package com.example.payment.core.domain;

import com.example.payment.utilities.PaymentStatus;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "PAY_PAYMENT")
@Getter
@NoArgsConstructor
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "paySeq")
    @SequenceGenerator(name = "paySeq", sequenceName = "SEQ_PAY_PAYMENT", allocationSize = 1)
    @Column(name = "PAYMENT_ID")
    private Long paymentId;

    @Column(name = "TRAN_ID")
    private Long tranId;

    @Column(name = "CARD_ID")
    private Long cardId;

    @Column(name = "AMOUNT")
    private Long amount;

    @Column(name = "STATUS")
    @Enumerated(EnumType.STRING) // enum 값 그대로 문자열로 db에 저장
    private PaymentStatus status;

    @Column(name = "RESPONSE_CODE")
    private String responseCode;

    @Column(name = "CORRELATION_ID")
    private String correlationId;

    @Column(name = "CREATED_AT")
    private LocalDateTime createdAt;

    @Builder
    private Payment(Long tranId, Long cardId, Long amount, String correlationId) {
        this.tranId = tranId;
        this.cardId = cardId;
        this.amount = amount;
        this.correlationId = correlationId;
        this.createdAt = LocalDateTime.now();
    }


    public void setStatus(PaymentStatus status) {
        this.status = status;
    }

    public void setResponseCode(String responseCode) {
        this.responseCode = responseCode;
    }
}
