package com.zjgsu.zxy.drivingbehavior;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import com.zjgsu.zxy.common.*;

@SpringBootApplication
@org.springframework.context.annotation.Import({ApiErrors.class, RemoteConfig.class, RemoteErrors.class, Messaging.class})
@org.springframework.cloud.openfeign.EnableFeignClients(clients = {VehicleClient.class})
public class DrivingBehaviorServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(DrivingBehaviorServiceApplication.class, args);
    }
}
