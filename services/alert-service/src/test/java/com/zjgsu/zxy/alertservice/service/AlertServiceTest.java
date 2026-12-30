package com.zjgsu.zxy.alertservice.service;

import com.zjgsu.zxy.alertservice.dto.AlertRequest;
import com.zjgsu.zxy.alertservice.repository.AlertRepository;
import com.zjgsu.zxy.common.VehicleClient;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AlertServiceTest {
    @Test
    void unavailableVehicleServicePreventsWrite() {
        var vehicles = mock(VehicleClient.class);
        var alerts = mock(AlertRepository.class);
        var service = new AlertService(alerts, vehicles, event -> {});
        when(vehicles.get(1L)).thenThrow(new ResponseStatusException(org.springframework.http.HttpStatus.SERVICE_UNAVAILABLE));
        var request = new AlertRequest();
        request.setVehicleId(1L);
        request.setAlertType("碰撞");
        request.setLevel(1);
        assertThrows(ResponseStatusException.class, () -> service.createAlert(request));
        verifyNoInteractions(alerts);
    }
}
