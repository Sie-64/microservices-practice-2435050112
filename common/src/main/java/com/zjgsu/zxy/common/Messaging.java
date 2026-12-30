package com.zjgsu.zxy.common;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.transaction.event.TransactionalEventListener;

public class Messaging {
    public static final String VIOLATIONS = "drive.violations.v1";
    public static final String NOTIFICATIONS = "drive.notifications.v1";
    public record Violation(String eventId, Long vehicleId, Long ownerId, String type, int level) {}
    public record Created(Long alertId, Long vehicleId, Long ownerId, String type) {}

    @Bean
    Declarables queues() {
        return new Declarables(queue(VIOLATIONS), queue(NOTIFICATIONS),
                new Queue(VIOLATIONS + ".dead"), new Queue(NOTIFICATIONS + ".dead"));
    }

    private Queue queue(String name) {
        return QueueBuilder.durable(name).deadLetterExchange("").deadLetterRoutingKey(name + ".dead").build();
    }

    @Bean
    Jackson2JsonMessageConverter jsonMessages() {
        return new Jackson2JsonMessageConverter("com.zjgsu.zxy.common");
    }

    @Bean
    Publisher publisher(RabbitTemplate rabbit) { return new Publisher(rabbit); }

    public record Publisher(RabbitTemplate rabbit) {
        @TransactionalEventListener
        public void sendViolation(Violation event) { rabbit.convertAndSend(VIOLATIONS, event); }

        @TransactionalEventListener
        public void sendNotification(Created event) { rabbit.convertAndSend(NOTIFICATIONS, event); }
    }
}
