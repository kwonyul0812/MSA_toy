package com.example.clr.core.service;

import com.example.clr.api.model.PaymentEvent;
import com.example.clr.config.RabbitConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class PaymentEventListener {

    @RabbitListener(queues = RabbitConfig.APPROVED_QUEUE)
    public void onApproved(PaymentEvent event) {
        log.info("[BIZ] clr received {} {}", event.getPaymentId(), event.getStatus());
    }
}
