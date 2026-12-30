package com.zjgsu.zxy.alertservice.controller;

import com.zjgsu.zxy.alertservice.dto.AlertRequest;
import com.zjgsu.zxy.alertservice.service.AlertService;
import com.zjgsu.zxy.common.Api;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/alerts")
public class AlertController {
    public record Change(String status) {}
    private final AlertService service;
    public AlertController(AlertService service) { this.service = service; }

    @PostMapping
    public Api<?> create(@RequestBody AlertRequest input) { return Api.ok(service.createAlert(input)); }

    @GetMapping("/vehicle/{vehicleId}")
    public Api<?> list(@PathVariable Long vehicleId) { return Api.ok(service.list(vehicleId)); }

    @PatchMapping("/{id}")
    public Api<?> change(@PathVariable Long id, @RequestBody Change input) {
        return Api.ok(service.transition(id, input.status()));
    }
}
