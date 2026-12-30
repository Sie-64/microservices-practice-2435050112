package com.zjgsu.zxy.common;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "vehicle-service")
public interface VehicleClient {
    record Access(long id, Long ownerId) {}

    @GetMapping("/api/vehicles/{id}")
    Api<Access> get(@PathVariable("id") Long id);
}
