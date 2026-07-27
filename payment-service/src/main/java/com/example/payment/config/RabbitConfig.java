package com.example.payment.config;

import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    public static final String PAYMENT_DIRECT_EX = "payment.direct.ex";
    public static final String PAYMENT_TOPIC_EX = "payment.topic.ex";
    public static final String PAYMENT_APPROVED = "payment.approved";
    public static final String PAYMENT_SETTLE = "payment.*";

    @Bean
    public DirectExchange paymentExchange() {
        return new DirectExchange(PAYMENT_DIRECT_EX);
    }

    @Bean
    public TopicExchange settleExchange() {
        return new TopicExchange(PAYMENT_TOPIC_EX);
    }

    @Bean
    public Jackson2JsonMessageConverter converter() {
        return new Jackson2JsonMessageConverter();
    }

}
