package com.example.payment.core.service;

import com.example.payment.api.model.PaymentEvent;
import com.example.payment.api.model.PaymentRequest;
import com.example.payment.api.model.PaymentResponse;
import com.example.payment.core.domain.Card;
import com.example.payment.core.domain.Payment;
import com.example.payment.core.repository.CardRepository;
import com.example.payment.core.repository.PaymentRepository;
import com.example.payment.utilities.BizException;
import com.example.payment.utilities.ErrorCode;
import com.example.payment.utilities.PaymentStatus;
import com.example.payment.utilities.ResponseCode;
import com.konasl.commonlib.springweb.correlation.core.ContextField;
import com.konasl.commonlib.springweb.correlation.core.RequestContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;

@Service
@Slf4j
public class PaymentService {

    private final StringRedisTemplate redisTemplate;
    private final CardRepository cardRepository;
    private final PaymentRepository paymentRepository;
    private final PaymentEventPublisher paymentEventPublisher;

    @Autowired
    public PaymentService(StringRedisTemplate redisTemplate, CardRepository cardRepository,
                          PaymentRepository paymentRepository, PaymentEventPublisher paymentEventPublisher) {
        this.redisTemplate = redisTemplate;
        this.cardRepository = cardRepository;
        this.paymentRepository = paymentRepository;
        this.paymentEventPublisher = paymentEventPublisher;
    }

    @Transactional(rollbackFor = Exception.class)
    public PaymentResponse approve(PaymentRequest request) {

        String key = "pay:tran:" + request.getTranId();
        Boolean first = redisTemplate.opsForValue()
                .setIfAbsent(key, "PROCESSING", Duration.ofMinutes(10)); // 키 생성 성공시 true 아니면 false
        if (Boolean.FALSE.equals(first)) {
            throw new BizException(ErrorCode.INVALID_REQUEST); // 중복 결제 차단
        }

        // 비관적 락 시작
        Card card = cardRepository.findByIdForUpdate(request.getCardId())
                .orElseThrow(() -> new BizException(ErrorCode.INVALID_REQUEST));

        String correlationId = RequestContext.get(ContextField.CORRELATION_ID);

        // 거래 생성
        Payment payment = Payment.builder()
                .tranId(request.getTranId())
                .cardId(request.getCardId())
                .amount(request.getAmount())
                .correlationId(correlationId)
                .build();

        // 검증
        if (!card.getStatus().equals("ACTIVE")) {
            payment.setStatus(PaymentStatus.DECLINED);
            payment.setResponseCode(ResponseCode.BLOCKED.getCode());
        } else if (card.getBalance() < request.getAmount()) {
            payment.setStatus(PaymentStatus.DECLINED);
            payment.setResponseCode(ResponseCode.INSUFFICIENT.getCode());
        } else {
            card.setBalance(card.getBalance() - request.getAmount());

            cardRepository.save(card);
            payment.setStatus(PaymentStatus.APPROVED);
            payment.setResponseCode(ResponseCode.APPROVED.getCode());

            PaymentEvent paymentEvent = new PaymentEvent(payment.getPaymentId(), payment.getStatus().name());
            paymentEventPublisher.publishApproved(paymentEvent);
        }

        return PaymentResponse.from(paymentRepository.save(payment));
    }

    @Transactional(rollbackFor = Exception.class)
    public PaymentResponse cancel(Long paymentId) {

        String key = "pay:payId:" + paymentId;
        // 멱등키 10초로 생성
        Boolean first = redisTemplate.opsForValue().setIfAbsent(key, "PROCESSING", Duration.ofSeconds(10));

        if (Boolean.FALSE.equals(first)) {
            log.error("중복 결제 요청");
            throw new BizException(ErrorCode.INVALID_REQUEST); // 중복 취소 차단
        }

        Payment payment = paymentRepository.findByIdForUpdate(paymentId)
                .orElseThrow(() -> new BizException(ErrorCode.PAYMENT_NOT_FOUND));

        if (!(payment.getStatus() == PaymentStatus.APPROVED)) { // 승인건 검증
            throw new BizException(ErrorCode.INVALID_REQUEST);
        }

        Card card = cardRepository.findByIdForUpdate(payment.getCardId()) // 카드 조회
                .orElseThrow(() -> new BizException(ErrorCode.INVALID_REQUEST));

        payment.setStatus(PaymentStatus.CANCELED);
        card.setBalance(card.getBalance() + payment.getAmount()); // 잔액 복원

        paymentRepository.save(payment);
        cardRepository.save(card);


        return PaymentResponse.from(payment);
    }
}
