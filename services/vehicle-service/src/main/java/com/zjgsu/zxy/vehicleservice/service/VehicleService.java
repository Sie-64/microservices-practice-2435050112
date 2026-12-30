package com.zjgsu.zxy.vehicleservice.service;

import com.zjgsu.zxy.common.Actor;
import com.zjgsu.zxy.vehicleservice.entity.Vehicle;
import com.zjgsu.zxy.vehicleservice.repository.VehicleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;

@Service
public class VehicleService {
    public record Input(String plateNumber, String brand) {}
    public record View(Long id, Long ownerId, String plateNumber, String brand) {
        View(Vehicle v) { this(v.getId(), v.getOwnerId(), v.getPlateNumber(), v.getBrand()); }
    }
    private final VehicleRepository vehicles;
    public VehicleService(VehicleRepository vehicles) { this.vehicles = vehicles; }

    public java.util.List<View> list() {
        Actor actor = Actor.current();
        var rows = actor.admin() ? vehicles.findAll() : vehicles.findByOwnerId(actor.id());
        return rows.stream().filter(v -> !v.isArchived()).map(View::new).toList();
    }

    private Vehicle authorized(Long id) {
        Actor actor = Actor.current();
        Vehicle v = vehicles.findById(id).filter(row -> !row.isArchived())
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "车辆不存在"));
        if (!actor.admin() && !Long.valueOf(actor.id()).equals(v.getOwnerId()))
            throw new ResponseStatusException(FORBIDDEN, "无权访问此车辆");
        return v;
    }

    public View detail(Long id) { return new View(authorized(id)); }

    @Transactional
    public View save(Long id, Input input) {
        if (input.plateNumber() == null || input.plateNumber().isBlank() || input.plateNumber().length() > 32
                || input.brand() == null || input.brand().isBlank() || input.brand().length() > 64)
            throw new IllegalArgumentException("请提供有效车牌和品牌");
        Vehicle v = id == null ? new Vehicle() : authorized(id);
        if (id == null) v.setOwnerId(Actor.current().id());
        v.setPlateNumber(input.plateNumber().strip());
        v.setBrand(input.brand().strip());
        return new View(vehicles.save(v));
    }

    @Transactional
    public void archive(Long id) { authorized(id).archive(); }
}
