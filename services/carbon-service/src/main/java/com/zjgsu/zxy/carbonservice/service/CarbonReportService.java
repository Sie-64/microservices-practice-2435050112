package com.zjgsu.zxy.carbonservice.service;

import com.zjgsu.zxy.carbonservice.config.CarbonFactorProperties;
import com.zjgsu.zxy.carbonservice.dto.CarbonReportRequest;
import com.zjgsu.zxy.carbonservice.dto.CarbonReportResponse;
import com.zjgsu.zxy.carbonservice.dto.DrivingReportSnapshot;
import com.zjgsu.zxy.carbonservice.entity.CarbonReport;
import com.zjgsu.zxy.carbonservice.exception.ResourceNotFoundException;
import com.zjgsu.zxy.carbonservice.repository.CarbonReportRepository;
import org.springframework.stereotype.Service;

import com.zjgsu.zxy.common.VehicleClient;
import com.zjgsu.zxy.carbonservice.DrivingClient;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.List;

@Service
public class CarbonReportService {

    private final CarbonReportRepository repository;
    private final VehicleClient vehicles;
    private final DrivingClient drivingClient;
    private final CarbonFactorProperties factors;

    public CarbonReportService(CarbonReportRepository repository, VehicleClient vehicles,
                               DrivingClient drivingClient, CarbonFactorProperties factors) {
        this.repository = repository;
        this.vehicles = vehicles;
        this.drivingClient = drivingClient;
        this.factors = factors;
    }

    public CarbonReportResponse generateReport(CarbonReportRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("碳排报告请求不能为空");
        }
        validateVehicleId(request.getVehicleId());
        String month = parseMonth(request.getMonth()).toString();
        DrivingReportSnapshot driving = drivingClient.monthly(request.getVehicleId(), month).data();

        BigDecimal co2Kg = driving.totalFuelLiters()
                .multiply(factors.getGasolineKgPerLiter())
                .add(driving.totalEnergyKwh().multiply(factors.getGridKgPerKwh()))
                .setScale(3, RoundingMode.HALF_UP);

        CarbonReport report = repository.findByVehicleIdAndMonth(
                        request.getVehicleId(), month)
                .orElseGet(CarbonReport::new);
        report.setVehicleId(request.getVehicleId());
        report.setMonth(month);
        report.setTotalDistanceKm(driving.totalDistanceKm());
        report.setFuelLiters(driving.totalFuelLiters());
        report.setEnergyKwh(driving.totalEnergyKwh());
        report.setCo2Kg(co2Kg);
        // Match MySQL DATETIME(6) so the creation response survives a database round trip.
        report.setCalculatedAt(LocalDateTime.now().truncatedTo(java.time.temporal.ChronoUnit.MICROS));

        return toResponse(repository.save(report));
    }

    public List<CarbonReportResponse> getReports(Long vehicleId) {
        validateVehicleId(vehicleId);
        vehicles.get(vehicleId);
        return repository.findByVehicleIdOrderByMonthDesc(vehicleId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public CarbonReportResponse getReport(Long vehicleId, String month) {
        validateVehicleId(vehicleId);
        vehicles.get(vehicleId);
        String parsedMonth = parseMonth(month).toString();
        CarbonReport report = repository.findByVehicleIdAndMonth(vehicleId, parsedMonth)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "车辆 " + vehicleId + " 在 " + parsedMonth + " 没有碳排报告"));
        return toResponse(report);
    }

    private void validateVehicleId(Long vehicleId) {
        if (vehicleId == null || vehicleId <= 0) {
            throw new IllegalArgumentException("vehicleId 必须是正整数");
        }
    }

    private YearMonth parseMonth(String month) {
        try {
            return YearMonth.parse(month);
        } catch (DateTimeParseException | NullPointerException exception) {
            throw new IllegalArgumentException("month 必须使用 YYYY-MM 格式");
        }
    }

    private CarbonReportResponse toResponse(CarbonReport report) {
        return new CarbonReportResponse(
                report.getId(),
                report.getVehicleId(),
                report.getMonth(),
                report.getTotalDistanceKm(),
                report.getFuelLiters(),
                report.getEnergyKwh(),
                report.getCo2Kg(),
                report.getCalculatedAt());
    }
}
