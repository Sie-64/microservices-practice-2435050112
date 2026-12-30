package com.zjgsu.zxy.carbonservice;

import com.zjgsu.zxy.common.Api;
import com.zjgsu.zxy.carbonservice.dto.DrivingReportSnapshot;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "driving-behavior-service")
public interface DrivingClient {
    @GetMapping("/api/driving-reports/vehicle/{id}/monthly")
    Api<DrivingReportSnapshot> monthly(@PathVariable("id") Long id, @RequestParam("month") String month);
}
