package com.example.clr.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    public static final String PAYMENT_DIRECT_EX = "payment.direct.ex"; // exchange
    public static final String PAYMENT_TOPIC_EX = "payment.topic.ex";
    public static final String PAYMENT_APPROVED = "payment.approved"; // routing key
    public static final String PAYMENT_SETTLE = "payment.*";
    public static final String APPROVED_QUEUE = "approved.queue"; // queue
    public static final String SETTLE_QUEUE = "settle.queue";

    public static final String DL_EXCHANGE = "dlExchange"; // dead letter exchange
    public static final String DL_ROUTINGKEY = "dlRoutingKey"; // dead letter routing-key
    public static final String DL_QUEUE = "dlQueue"; // dead letter Queue

    @Bean
    public DirectExchange paymentExchange() {
        return new DirectExchange(PAYMENT_DIRECT_EX);
    }

    @Bean
    public Queue approvedQueue() {
        return QueueBuilder.durable(APPROVED_QUEUE)
                .withArgument("x-dead-letter-exchange", DL_EXCHANGE)
                .withArgument("x-dead-letter-routing-key", DL_ROUTINGKEY)
                .build();
    }

    @Bean
    public Binding approvedBinding() {
        return BindingBuilder.bind(approvedQueue()).to(paymentExchange()).with(PAYMENT_APPROVED);
    }

    @Bean
    public TopicExchange settleExchange() {
        return new TopicExchange(PAYMENT_TOPIC_EX);
    }

    @Bean
    public Queue settleQueue() {
        return new Queue(SETTLE_QUEUE, true);
    }

    @Bean
    public Binding settleBinding() {
        return BindingBuilder.bind(settleQueue()).to(settleExchange()).with(PAYMENT_SETTLE);
    }

    @Bean
    public DirectExchange dlExchange() {
        return new DirectExchange(DL_EXCHANGE);
    }

    @Bean
    public Queue dlQueue() {
        return new Queue(DL_QUEUE, true);
    }

    @Bean
    public Binding dlBinding() {
        return BindingBuilder.bind(dlQueue()).to(dlExchange()).with(DL_ROUTINGKEY);
    }

    @Bean
    public Jackson2JsonMessageConverter converter() {
        return new Jackson2JsonMessageConverter();
    }
}
