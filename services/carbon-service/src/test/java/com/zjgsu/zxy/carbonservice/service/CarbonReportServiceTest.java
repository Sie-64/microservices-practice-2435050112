package com.zjgsu.zxy.carbonservice.service;

import com.zjgsu.zxy.carbonservice.config.CarbonFactorProperties;
import com.zjgsu.zxy.carbonservice.dto.CarbonReportRequest;
import com.zjgsu.zxy.carbonservice.dto.CarbonReportResponse;
import com.zjgsu.zxy.carbonservice.dto.DrivingReportSnapshot;
import com.zjgsu.zxy.carbonservice.entity.CarbonReport;
import com.zjgsu.zxy.carbonservice.repository.CarbonReportRepository;
import com.zjgsu.zxy.common.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import com.zjgsu.zxy.carbonservice.DrivingClient;
import com.zjgsu.zxy.carbonservice.dto.DrivingReportSnapshot;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CarbonReportServiceTest {

    @Mock
    private CarbonReportRepository repository;

    @Mock private VehicleClient vehicles;
    @Mock private DrivingClient driving;
    private CarbonReportService service;

    @BeforeEach
    void setUp() {
        service = new CarbonReportService(repository, vehicles, driving, new CarbonFactorProperties());
    }

    @Test
    void calculatesAndPersistsCarbonReport() {
        when(driving.monthly(1L, "2026-11")).thenReturn(Api.ok(new DrivingReportSnapshot(
                1L, "2026-11", 2, new java.math.BigDecimal("100"), new java.math.BigDecimal("10"),
                new java.math.BigDecimal("20"), 1, 1, 0, 94)));
        when(repository.findByVehicleIdAndMonth(1L, "2026-11"))
                .thenReturn(Optional.empty());
        when(repository.save(any(CarbonReport.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));


        CarbonReportResponse response = service.generateReport(request());


        assertThat(response.calculatedAt().getNano() % 1000).isZero();
        assertThat(response.co2Kg()).isEqualByComparingTo("34.720");
        assertThat(response.totalDistanceKm()).isEqualByComparingTo("100.000");
    }

    @Test
    void returnsServiceUnavailableWhenDrivingServiceHasNoInstance() {
        when(driving.monthly(1L, "2026-11"))
                .thenThrow(new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "driving-behavior-service"));
        assertThatThrownBy(() -> service.generateReport(request()))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("driving-behavior-service");
    }

    private CarbonReportRequest request() {
        CarbonReportRequest request = new CarbonReportRequest();
        request.setVehicleId(1L);
        request.setMonth("2026-11");
        return request;
    }
}
