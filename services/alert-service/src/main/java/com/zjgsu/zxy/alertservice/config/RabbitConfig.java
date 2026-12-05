package com.zjgsu.zxy.alertservice.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {
    public static final String EXCHANGE_NAME = "alert.exchange";
    public static final String QUEUE_NAME = "alert.notification.queue";
    public static final String ROUTING_KEY = "alert.created";

    @Bean
    public TopicExchange alertExchange() {
        return new TopicExchange(EXCHANGE_NAME);
    }

    @Bean
    public Queue alertQueue() {
        return new Queue(QUEUE_NAME);
    }

    @Bean
    public Binding alertBinding() {
        return BindingBuilder.bind(alertQueue()).to(alertExchange()).with(ROUTING_KEY);
    }
}
