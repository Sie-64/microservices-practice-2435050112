package com.zjgsu.zxy.alertservice;

import com.zjgsu.zxy.alertservice.repository.AlertRepository;
import com.zjgsu.zxy.alertservice.service.AlertService;
import com.zjgsu.zxy.common.Messaging;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
class AlertServiceApplicationTests {
    @Autowired AlertService service;
    @Autowired AlertRepository alerts;

    @Test @Transactional
    void duplicateEventProducesOneAlert() {
        var event = new Messaging.Violation("7:HIGH_SPEED", 5L, 1L, "HIGH_SPEED", 3);
        service.onViolation(event);
        service.onViolation(event);
        org.junit.jupiter.api.Assertions.assertEquals(1, alerts.findByVehicleId(5L).size());
    }
}
