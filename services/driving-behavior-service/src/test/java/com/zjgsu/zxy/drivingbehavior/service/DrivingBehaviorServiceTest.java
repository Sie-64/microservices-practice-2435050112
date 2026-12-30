package com.zjgsu.zxy.drivingbehavior.service;

import com.zjgsu.zxy.drivingbehavior.dto.DrivingEventRequest;
import com.zjgsu.zxy.drivingbehavior.dto.DrivingReportResponse;
import com.zjgsu.zxy.drivingbehavior.entity.DrivingEvent;
import com.zjgsu.zxy.drivingbehavior.repository.DrivingEventRepository;
import com.zjgsu.zxy.common.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.context.ApplicationEventPublisher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DrivingBehaviorServiceTest {

    @Mock
    private DrivingEventRepository repository;

    @Mock private VehicleClient vehicles;
    @Mock private ApplicationEventPublisher events;
    private DrivingBehaviorService service;

    @BeforeEach
    void setUp() {
        service = new DrivingBehaviorService(repository, vehicles, events);
    }

    @Test
    void createsEventAfterVehicleDiscovery() {
        when(vehicles.get(1L)).thenReturn(Api.ok(new VehicleClient.Access(1L, 2L)));
        when(repository.save(any(DrivingEvent.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));


        DrivingEvent event = service.createEvent(request());


        assertThat(event.getVehicleId()).isEqualTo(1L);
        assertThat(event.getDistanceKm()).isEqualByComparingTo("12.5");
        assertThat(event.getFuelLiters()).isEqualByComparingTo("1.2");
        assertThat(event.getCreatedAt()).isNotNull();
    }

    @Test
    void returnsServiceUnavailableWhenNoVehicleInstanceExists() {
        when(vehicles.get(1L))
                .thenThrow(new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "vehicle-service"));
        assertThatThrownBy(() -> service.createEvent(request()))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("vehicle-service");
    }

    @Test
    void calculatesMonthlyDrivingReport() {
        DrivingEvent first = event("10.0", "1.0", "0", 2, 1, "130");
        DrivingEvent second = event("5.0", "0.5", "0", 1, 1, "90");
        when(repository.findByVehicleIdAndOccurredAtGreaterThanEqualAndOccurredAtLessThan(
                any(), any(), any())).thenReturn(List.of(first, second));

        DrivingReportResponse report = service.buildMonthlyReport(1L, "2026-11");

        assertThat(report.tripCount()).isEqualTo(2);
        assertThat(report.totalDistanceKm()).isEqualByComparingTo("15.000");
        assertThat(report.harshAccelerationCount()).isEqualTo(3);
        assertThat(report.harshBrakingCount()).isEqualTo(2);
        assertThat(report.highSpeedEventCount()).isEqualTo(1);
        assertThat(report.score()).isEqualTo(86);
    }

    private DrivingEventRequest request() {
        DrivingEventRequest request = new DrivingEventRequest();
        request.setVehicleId(1L);
        request.setOccurredAt(LocalDateTime.of(2026, 11, 7, 9, 0));
        request.setDistanceKm(new BigDecimal("12.5"));
        request.setFuelLiters(new BigDecimal("1.2"));
        request.setEnergyKwh(BigDecimal.ZERO);
        request.setHarshAccelerationCount(1);
        request.setHarshBrakingCount(0);
        request.setMaxSpeedKph(new BigDecimal("88"));
        return request;
    }

    private DrivingEvent event(
            String distance,
            String fuel,
            String energy,
            int acceleration,
            int braking,
            String speed) {
        DrivingEvent event = new DrivingEvent();
        event.setVehicleId(1L);
        event.setOccurredAt(LocalDateTime.of(2026, 11, 7, 9, 0));
        event.setDistanceKm(new BigDecimal(distance));
        event.setFuelLiters(new BigDecimal(fuel));
        event.setEnergyKwh(new BigDecimal(energy));
        event.setHarshAccelerationCount(acceleration);
        event.setHarshBrakingCount(braking);
        event.setMaxSpeedKph(new BigDecimal(speed));
        event.setCreatedAt(LocalDateTime.now());
        return event;
    }
}
