package com.zjgsu.zxy.userservice.config;

import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {
    public static final String QUEUE_NAME = "alert.notification.queue";

    @Bean
    public Queue alertNotificationQueue() {
        return new Queue(QUEUE_NAME);
    }
}
