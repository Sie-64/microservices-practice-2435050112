package com.zjgsu.zxy.carbonservice;

import com.zjgsu.zxy.carbonservice.config.CarbonFactorProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

import com.zjgsu.zxy.common.*;

@SpringBootApplication
@org.springframework.context.annotation.Import({ApiErrors.class, RemoteConfig.class, RemoteErrors.class})
@org.springframework.cloud.openfeign.EnableFeignClients(clients = {VehicleClient.class, DrivingClient.class})
@EnableConfigurationProperties(CarbonFactorProperties.class)
public class CarbonServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(CarbonServiceApplication.class, args);
    }
}
