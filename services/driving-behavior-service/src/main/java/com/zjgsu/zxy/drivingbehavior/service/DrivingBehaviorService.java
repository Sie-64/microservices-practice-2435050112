package com.zjgsu.zxy.drivingbehavior.service;

import com.zjgsu.zxy.drivingbehavior.dto.DrivingEventRequest;
import com.zjgsu.zxy.drivingbehavior.dto.DrivingReportResponse;
import com.zjgsu.zxy.drivingbehavior.entity.DrivingEvent;
import com.zjgsu.zxy.drivingbehavior.exception.ResourceNotFoundException;
import com.zjgsu.zxy.drivingbehavior.repository.DrivingEventRepository;
import org.springframework.stereotype.Service;

import com.zjgsu.zxy.common.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.List;

@Service
public class DrivingBehaviorService {

    @org.springframework.beans.factory.annotation.Value("${driving.speed-kph:120}")
    private BigDecimal speedThreshold = new BigDecimal("120");

    private final DrivingEventRepository repository;
    private final VehicleClient vehicles;
    private final org.springframework.context.ApplicationEventPublisher events;
    @org.springframework.beans.factory.annotation.Value("${driving.harsh-count:3}")
    private int harshCount = 3;

    public DrivingBehaviorService(DrivingEventRepository repository, VehicleClient vehicles,
                                  org.springframework.context.ApplicationEventPublisher events) {
        this.repository = repository;
        this.vehicles = vehicles;
        this.events = events;
    }

    @org.springframework.transaction.annotation.Transactional
    public DrivingEvent createEvent(DrivingEventRequest request) {
        validateRequest(request);
        Long owner = vehicles.get(request.getVehicleId()).data().ownerId();

        DrivingEvent event = new DrivingEvent();
        event.setVehicleId(request.getVehicleId());
        event.setOccurredAt(request.getOccurredAt());
        event.setDistanceKm(request.getDistanceKm());
        event.setFuelLiters(zeroIfNull(request.getFuelLiters()));
        event.setEnergyKwh(zeroIfNull(request.getEnergyKwh()));
        event.setHarshAccelerationCount(zeroIfNull(request.getHarshAccelerationCount()));
        event.setHarshBrakingCount(zeroIfNull(request.getHarshBrakingCount()));
        event.setMaxSpeedKph(zeroIfNull(request.getMaxSpeedKph()));
        event.setCreatedAt(LocalDateTime.now());
        DrivingEvent saved = repository.save(event);
        if (event.getMaxSpeedKph().compareTo(speedThreshold) > 0)
            violation(saved, owner, "HIGH_SPEED", 3);
        if (event.getHarshBrakingCount() >= harshCount)
            violation(saved, owner, "HARSH_BRAKING", 2);
        if (event.getHarshAccelerationCount() >= harshCount)
            violation(saved, owner, "HARSH_ACCELERATION", 2);
        return saved;
    }

    private void violation(DrivingEvent event, Long owner, String type, int level) {
        events.publishEvent(new Messaging.Violation(event.getId() + ":" + type,
                event.getVehicleId(), owner, type, level));
    }

    public List<DrivingEvent> getEvents(Long vehicleId) {
        validateVehicleId(vehicleId);
        vehicles.get(vehicleId);
        return repository.findByVehicleIdOrderByOccurredAtDesc(vehicleId);
    }

    public DrivingReportResponse buildMonthlyReport(Long vehicleId, String month) {
        validateVehicleId(vehicleId);
        vehicles.get(vehicleId);
        YearMonth yearMonth = parseMonth(month);
        LocalDateTime start = yearMonth.atDay(1).atStartOfDay();
        LocalDateTime end = start.plusMonths(1);
        List<DrivingEvent> events =
                repository.findByVehicleIdAndOccurredAtGreaterThanEqualAndOccurredAtLessThan(vehicleId, start, end);

        if (events.isEmpty()) {
            throw new ResourceNotFoundException(
                    "车辆 " + vehicleId + " 在 " + yearMonth + " 没有驾驶数据");
        }

        BigDecimal distance = sum(events, DrivingEvent::getDistanceKm);
        BigDecimal fuel = sum(events, DrivingEvent::getFuelLiters);
        BigDecimal energy = sum(events, DrivingEvent::getEnergyKwh);
        int harshAcceleration = events.stream()
                .mapToInt(event -> event.getHarshAccelerationCount())
                .sum();
        int harshBraking = events.stream()
                .mapToInt(event -> event.getHarshBrakingCount())
                .sum();
        int highSpeedEvents = (int) events.stream()
                .filter(event -> event.getMaxSpeedKph().compareTo(speedThreshold) > 0)
                .count();

        int score = Math.max(
                0,
                100
                        - Math.min(30, harshAcceleration * 2)
                        - Math.min(30, harshBraking * 3)
                        - Math.min(20, highSpeedEvents * 2));

        return new DrivingReportResponse(
                vehicleId,
                yearMonth.toString(),
                events.size(),
                scale(distance),
                scale(fuel),
                scale(energy),
                harshAcceleration,
                harshBraking,
                highSpeedEvents,
                score);
    }

    private void validateRequest(DrivingEventRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("驾驶事件不能为空");
        }
        validateVehicleId(request.getVehicleId());
        if (request.getOccurredAt() == null) {
            throw new IllegalArgumentException("occurredAt 不能为空");
        }
        if (request.getDistanceKm() == null
                || request.getDistanceKm().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("distanceKm 必须大于 0");
        }
        requireNonNegative(request.getFuelLiters(), "fuelLiters");
        requireNonNegative(request.getEnergyKwh(), "energyKwh");
        requireNonNegative(request.getMaxSpeedKph(), "maxSpeedKph");
        requireNonNegative(request.getHarshAccelerationCount(), "harshAccelerationCount");
        requireNonNegative(request.getHarshBrakingCount(), "harshBrakingCount");
    }

    private void validateVehicleId(Long vehicleId) {
        if (vehicleId == null || vehicleId <= 0) {
            throw new IllegalArgumentException("vehicleId 必须是正整数");
        }
    }

    private void requireNonNegative(BigDecimal value, String field) {
        if (value != null && value.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(field + " 不能为负数");
        }
    }

    private void requireNonNegative(Integer value, String field) {
        if (value != null && value < 0) {
            throw new IllegalArgumentException(field + " 不能为负数");
        }
    }

    private YearMonth parseMonth(String month) {
        try {
            return YearMonth.parse(month);
        } catch (DateTimeParseException | NullPointerException exception) {
            throw new IllegalArgumentException("month 必须使用 YYYY-MM 格式");
        }
    }

    private BigDecimal sum(
            List<DrivingEvent> events,
            java.util.function.Function<DrivingEvent, BigDecimal> extractor) {
        return events.stream()
                .map(extractor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal scale(BigDecimal value) {
        return value.setScale(3, RoundingMode.HALF_UP);
    }

    private BigDecimal zeroIfNull(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private int zeroIfNull(Integer value) {
        return value == null ? 0 : value;
    }
}
