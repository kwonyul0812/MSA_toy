package com.example.payment.core.service;

import com.example.payment.api.model.PaymentEvent;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class PaymentEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    @Autowired
    public PaymentEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @Async("notifyExecutor")
    public void publishApproved(PaymentEvent event) {
        rabbitTemplate.convertAndSend("payment.exchange", "payment.approved", event);
    }
}
