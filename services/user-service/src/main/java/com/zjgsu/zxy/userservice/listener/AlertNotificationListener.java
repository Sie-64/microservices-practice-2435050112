package com.zjgsu.zxy.userservice.listener;

import com.zjgsu.zxy.common.Messaging;
import com.zjgsu.zxy.userservice.entity.Notice;
import com.zjgsu.zxy.userservice.repository.Notices;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class AlertNotificationListener {
    private final Notices notices;

    public AlertNotificationListener(Notices notices) { this.notices = notices; }

    @RabbitListener(queues = Messaging.NOTIFICATIONS)
    public void receiveMessage(Messaging.Created event) {
        if (!notices.existsByAlertId(event.alertId())) notices.save(new Notice(event));
    }
}
