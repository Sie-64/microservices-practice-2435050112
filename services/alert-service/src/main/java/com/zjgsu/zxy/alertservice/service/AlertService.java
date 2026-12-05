package com.zjgsu.zxy.alertservice.service;

import com.zjgsu.zxy.alertservice.client.VehicleClient;
import com.zjgsu.zxy.alertservice.config.RabbitConfig;
import com.zjgsu.zxy.alertservice.entity.Alert;
import com.zjgsu.zxy.alertservice.repository.AlertRepository;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AlertService {
    private final AlertRepository alertRepository;
    private final VehicleClient vehicleClient; // 注入 Feign 客户端
    private final RabbitTemplate rabbitTemplate;

    public AlertService(AlertRepository alertRepository, VehicleClient vehicleClient, RabbitTemplate rabbitTemplate) {
        this.alertRepository = alertRepository;
        this.vehicleClient = vehicleClient;
        this.rabbitTemplate = rabbitTemplate;
    }

    public Alert createAlert(Alert alert) {
        // 1. 本地业务规则校验
        if (alert.getLevel() == null || alert.getLevel() < 1 || alert.getLevel() > 3) {
            throw new IllegalArgumentException("告警等级不合法，必须在 1-3 之间");
        }

        // 2. 核心改造：像调用本地方法一样调用远程服务
        try {
            vehicleClient.getVehicleById(alert.getVehicleId());
        } catch (Exception e) {
            // 捕获抛出的降级异常
            throw new IllegalArgumentException(e.getMessage());
        }

        // 3. 校验通过，保存数据
        alert.setStatus("pending");
        Alert savedAlert = alertRepository.save(alert);

        // 🎯 核心：发送 MQ 消息
        String message = "车辆ID:" + alert.getVehicleId() + " 触发了告警类型:" + alert.getAlertType();
        rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE_NAME, RabbitConfig.ROUTING_KEY, message);
        System.out.println(" [x] 生产者发送消息成功: " + message);

        return savedAlert;
    }

    public List<Alert> getAlertsByVehicle(Long vehicleId) {
        return alertRepository.findByVehicleId(vehicleId);
    }
}
