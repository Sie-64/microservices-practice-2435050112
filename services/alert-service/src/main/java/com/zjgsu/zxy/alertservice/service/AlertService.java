package com.zjgsu.zxy.alertservice.service;

import com.zjgsu.zxy.alertservice.dto.AlertRequest;
import com.zjgsu.zxy.alertservice.entity.Alert;
import com.zjgsu.zxy.alertservice.repository.AlertRepository;
import com.zjgsu.zxy.common.*;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;

@Service
public class AlertService {
    private final AlertRepository alerts;
    private final VehicleClient vehicles;
    private final ApplicationEventPublisher events;

    public AlertService(AlertRepository alerts, VehicleClient vehicles, ApplicationEventPublisher events) {
        this.alerts = alerts;
        this.vehicles = vehicles;
        this.events = events;
    }

    @Transactional
    public Alert createAlert(AlertRequest request) {
        if (request.getVehicleId() == null || request.getAlertType() == null || request.getAlertType().isBlank()
                || request.getAlertType().length() > 64 || request.getLevel() == null
                || request.getLevel() < 1 || request.getLevel() > 3)
            throw new IllegalArgumentException("请检查车辆、告警类型和等级 (1-3)");
        var vehicle = vehicles.get(request.getVehicleId()).data();
        return save(new Messaging.Violation(java.util.UUID.randomUUID().toString(), vehicle.id(),
                vehicle.ownerId(), request.getAlertType(), request.getLevel()));
    }

    @RabbitListener(queues = Messaging.VIOLATIONS)
    @Transactional
    public void onViolation(Messaging.Violation event) {
        if (!alerts.existsByEventId(event.eventId())) save(event);
    }

    private Alert save(Messaging.Violation event) {
        Alert a = new Alert();
        a.setEventId(event.eventId());
        a.setVehicleId(event.vehicleId());
        a.setAlertType(event.type());
        a.setLevel(event.level());
        a.setStatus("PENDING");
        Alert saved = alerts.save(a);
        if (event.ownerId() != null)
            events.publishEvent(new Messaging.Created(saved.getId(), event.vehicleId(), event.ownerId(), event.type()));
        return saved;
    }

    public java.util.List<Alert> list(Long vehicleId) {
        vehicles.get(vehicleId);
        return alerts.findByVehicleId(vehicleId);
    }

    @Transactional
    public Alert transition(Long id, String next) {
        Alert alert = alerts.findById(id).orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "告警不存在"));
        vehicles.get(alert.getVehicleId());
        if (("PENDING".equalsIgnoreCase(alert.getStatus()) && "ACKNOWLEDGED".equals(next))
                || ("ACKNOWLEDGED".equals(alert.getStatus()) && "RESOLVED".equals(next))) {
            alert.setStatus(next);
            return alert;
        }
        throw new ResponseStatusException(CONFLICT, "不允许的告警状态变更");
    }
}
