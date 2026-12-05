package com.zjgsu.zxy.userservice.listener;

import com.zjgsu.zxy.userservice.config.RabbitConfig;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class AlertNotificationListener {

    @RabbitListener(queues = RabbitConfig.QUEUE_NAME)
    public void receiveMessage(String message) {
        System.out.println(" [x] 消费者收到消息: " + message);
        System.out.println(" [√] 已向车主发送通知短信！");
    }
}
