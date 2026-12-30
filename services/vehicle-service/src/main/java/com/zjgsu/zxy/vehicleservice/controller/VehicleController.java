package com.zjgsu.zxy.vehicleservice.controller;

import com.zjgsu.zxy.common.Api;
import com.zjgsu.zxy.vehicleservice.service.VehicleService;
import com.zjgsu.zxy.vehicleservice.service.VehicleService.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/vehicles")
public class VehicleController {
    private final VehicleService service;
    public VehicleController(VehicleService service) { this.service = service; }

    @ModelAttribute
    void instance(jakarta.servlet.http.HttpServletResponse response) {
        response.setHeader("X-Vehicle-Instance", System.getenv().getOrDefault("INSTANCE_NAME", "local"));
    }

    @GetMapping
    public Api<?> list() { return Api.ok(service.list()); }

    @GetMapping("/{id}")
    public Api<View> detail(@PathVariable Long id) { return Api.ok(service.detail(id)); }

    @PostMapping
    @ResponseStatus(org.springframework.http.HttpStatus.CREATED)
    public Api<View> create(@RequestBody Input input) { return Api.ok(service.save(null, input)); }

    @PutMapping("/{id}")
    public Api<View> update(@PathVariable Long id, @RequestBody Input input) { return Api.ok(service.save(id, input)); }

    @DeleteMapping("/{id}")
    public Api<Void> delete(@PathVariable Long id) {
        service.archive(id);
        return Api.ok(null);
    }
}
